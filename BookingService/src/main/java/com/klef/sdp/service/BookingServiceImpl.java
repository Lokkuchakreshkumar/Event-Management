package com.klef.sdp.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

	@Override
	public BookingResponse saveBooking(BookingRequest request) {
		// 1. Validate user existence via FeignClient (with token relaying)
		UserResponse user = userClient.getUserById(request.getUserId());
		if (user == null) {
			throw new IllegalArgumentException("User not found with id : " + request.getUserId());
		}

		// 2. Validate event existence
		EventResponse event = eventClient.getEventById(request.getEventId());
		if (event == null) {
			throw new IllegalArgumentException("Event not found with id : " + request.getEventId());
		}

		// 3. Atomically deduct seats in EventService
		eventClient.bookSeats(event.getId(), request.getQuantity());

		// 4. Calculate total amount if not explicitly provided
		double calculatedAmount = (request.getTotalAmount() != null && request.getTotalAmount() > 0)
				? request.getTotalAmount()
				: (event.getPrice() * request.getQuantity());

		Booking booking = Booking.builder()
				.userId(user.getId())
				.eventId(event.getId())
				.quantity(request.getQuantity())
				.totalAmount(calculatedAmount)
				.status("CONFIRMED")
				.build();

		Booking savedBooking = repository.save(booking);
		return mapToResponse(savedBooking);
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
		double calculatedAmount = (request.getTotalAmount() != null && request.getTotalAmount() > 0)
				? request.getTotalAmount()
				: (event.getPrice() * request.getQuantity());
		booking.setTotalAmount(calculatedAmount);

		Booking updatedBooking = repository.save(booking);
		return mapToResponse(updatedBooking);
	}

	@Override
	public void deleteBooking(Long id) {
		Booking booking = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id : " + id));

		// Release reserved seats back to the event
		eventClient.releaseSeats(booking.getEventId(), booking.getQuantity());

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
				.createdAt(booking.getCreatedAt())
				.updatedAt(booking.getUpdatedAt())
				.build();
	}
}