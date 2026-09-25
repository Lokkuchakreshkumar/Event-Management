package com.klef.sdp.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.entity.Booking;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.BookingRepository;

@Service
public class BookingServiceImpl implements BookingService {
	@Autowired
	private BookingRepository repository;

	@Override
	public BookingResponse saveBooking(BookingRequest request) {
		Booking booking = Booking.builder()
				.userId(request.getUserId())
				.eventId(request.getEventId())
				.quantity(request.getQuantity())
				.totalAmount(request.getTotalAmount() != null ? request.getTotalAmount() : 0.0)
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

		booking.setUserId(request.getUserId());
		booking.setEventId(request.getEventId());
		booking.setQuantity(request.getQuantity());
		if (request.getTotalAmount() != null) {
			booking.setTotalAmount(request.getTotalAmount());
		}

		Booking updatedBooking = repository.save(booking);
		return mapToResponse(updatedBooking);
	}

	@Override
	public void deleteBooking(Long id) {
		Booking booking = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id : " + id));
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
