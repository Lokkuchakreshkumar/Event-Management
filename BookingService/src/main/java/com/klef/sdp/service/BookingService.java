package com.klef.sdp.service;

import java.util.List;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;

public interface BookingService {
	// Ticket Holding & Confirmation Lifecycle
	BookingResponse holdTickets(BookingRequest request);
	BookingResponse confirmBooking(Long bookingId);
	void cancelHold(Long bookingId);

	// Direct Booking
	BookingResponse saveBooking(BookingRequest request);

	// Queries & CRUD
	List<BookingResponse> getAllBookings();
	BookingResponse getBookingById(Long id);
	BookingResponse updateBooking(Long id, BookingRequest request);
	void deleteBooking(Long id);
	List<BookingResponse> getBookingsByUserId(Long userId);
}