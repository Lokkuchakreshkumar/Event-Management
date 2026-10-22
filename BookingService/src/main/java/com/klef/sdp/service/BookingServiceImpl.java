package com.klef.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.klef.sdp.client.EventClient;
import com.klef.sdp.client.UserClient;
import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.entity.Booking;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.BookingRepository;

@Service
public class BookingServiceImpl implements BookingService {

	@Autowired
	private BookingRepository repository;

	@Autowired
	private UserClient userClient;

	@Autowired
	private EventClient eventClient;

	// 1. Temporary Seat Lock / Ticket Holding (10-minute TTL)
	@Override
	public BookingResponse holdTickets(BookingRequest request) {
		// Validate User via FeignClient
		UserResponse user = userClient.getUserById(request.getUserId());
		if (user == null) {
			throw new IllegalArgumentException("User not found with id: " + request.getUserId());
		}

		// Validate Event via FeignClient
		EventResponse event = eventClient.getEventById(request.getEventId());
		if (event == null) {
			throw new IllegalArgumentException("Event not found with id: " + request.getEventId());
		}

		// Atomically deduct seats in EventService
		eventClient.bookSeats(event.getId(), request.getQuantity());

		// Server-side automatic price calculation (Tamper-proof)
		double autoCalculatedTotal = event.getPrice() * request.getQuantity();

		// Save booking in HELD status with 10-minute expiry
		Booking booking = Booking.builder()
				.userId(user.getId())
				.eventId(event.getId())
				.quantity(request.getQuantity())
				.totalAmount(autoCalculatedTotal)
				.status("HELD")
				.holdExpiresAt(LocalDateTime.now().plusMinutes(10))
				.build();

		Booking savedBooking = repository.save(booking);
		return mapToResponse(savedBooking);
	}

	// 2. Confirm Booking (Triggered on Payment Success)
	@Override
	public BookingResponse confirmBooking(Long bookingId) {
		Booking booking = repository.findById(bookingId)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

		if (!"HELD".equalsIgnoreCase(booking.getStatus())) {
			throw new IllegalStateException("Cannot confirm booking. Current status is '" + booking.getStatus() + "'.");
		}

		// Check if the 10-minute hold window expired
		if (booking.getHoldExpiresAt() != null && LocalDateTime.now().isAfter(booking.getHoldExpiresAt())) {
			// Auto-release seats back to inventory
			eventClient.releaseSeats(booking.getEventId(), booking.getQuantity());
			booking.setStatus("EXPIRED");
			repository.save(booking);
			throw new IllegalStateException("Booking hold has expired. The seats have been released.");
		}

		// Mark permanently confirmed
		booking.setStatus("CONFIRMED");
		booking.setHoldExpiresAt(null);

		Booking confirmed = repository.save(booking);
		return mapToResponse(confirmed);
	}

	// 3. Cancel Hold (Triggered if user cancels checkout)
	@Override
	public void cancelHold(Long bookingId) {
		Booking booking = repository.findById(bookingId)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

		if ("HELD".equalsIgnoreCase(booking.getStatus()) || "CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
			// Return seats to EventService
			eventClient.releaseSeats(booking.getEventId(), booking.getQuantity());
			booking.setStatus("CANCELLED");
			booking.setHoldExpiresAt(null);
			repository.save(booking);
		} else {
			throw new IllegalStateException("Booking with status '" + booking.getStatus() + "' cannot be cancelled.");
		}
	}

	// Direct Booking (Hold + Immediate Confirmation)
	@Override
	public BookingResponse saveBooking(BookingRequest request) {
		BookingResponse held = holdTickets(request);
		return confirmBooking(held.getId());
	}

	// 4. Background Scheduled Job: Auto-Release Expired Holds Every 60 Seconds
	@Scheduled(fixedRate = 60000)
	@Transactional
	public void autoReleaseExpiredHolds() {
		List<Booking> expiredBookings = repository.findByStatusAndHoldExpiresAtBefore("HELD", LocalDateTime.now());

		for (Booking booking : expiredBookings) {
			try {
				// Release seats back to the Event inventory
				eventClient.releaseSeats(booking.getEventId(), booking.getQuantity());
				booking.setStatus("EXPIRED");
				repository.save(booking);
				System.out.println("[Auto-Expiry Job] Released " + booking.getQuantity()
						+ " seats for expired booking ID: " + booking.getId());
			} catch (Exception e) {
				System.err.println("[Auto-Expiry Job] Failed to release seats for booking ID "
						+ booking.getId() + ": " + e.getMessage());
			}
		}
	}

	@Override
	public List<BookingResponse> getAllBookings() {
		return repository.findAll()
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public BookingResponse getBookingById(Long id) {
		Booking booking = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id : " + id));
		return mapToResponse(booking);
	}

	@Override
	public BookingResponse updateBooking(Long id, BookingRequest request) {
		Booking booking = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id : " + id));

		UserResponse user = userClient.getUserById(request.getUserId());
		EventResponse event = eventClient.getEventById(request.getEventId());

		// Adjust seats if quantity changed
		int diff = request.getQuantity() - booking.getQuantity();
		if (diff > 0) {
			eventClient.bookSeats(event.getId(), diff);
		} else if (diff < 0) {
			eventClient.releaseSeats(event.getId(), -diff);
		}

		booking.setUserId(user.getId());
		booking.setEventId(event.getId());
		booking.setQuantity(request.getQuantity());
		booking.setTotalAmount(event.getPrice() * request.getQuantity());

		Booking updatedBooking = repository.save(booking);
		return mapToResponse(updatedBooking);
	}

	@Override
	public void deleteBooking(Long id) {
		Booking booking = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id : " + id));

		if ("HELD".equalsIgnoreCase(booking.getStatus()) || "CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
			eventClient.releaseSeats(booking.getEventId(), booking.getQuantity());
		}

		repository.delete(booking);
	}

	@Override
	public List<BookingResponse> getBookingsByUserId(Long userId) {
		return repository.findByUserId(userId)
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	private BookingResponse mapToResponse(Booking booking) {
		return BookingResponse.builder()
				.id(booking.getId())
				.userId(booking.getUserId())
				.eventId(booking.getEventId())
				.quantity(booking.getQuantity())
				.totalAmount(booking.getTotalAmount())
				.status(booking.getStatus())
				.holdExpiresAt(booking.getHoldExpiresAt())
				.createdAt(booking.getCreatedAt())
				.updatedAt(booking.getUpdatedAt())
				.build();
	}
}