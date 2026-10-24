package com.klef.sdp.service;

import java.util.List;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;

public interface BookingService {
	BookingResponse holdTickets(BookingRequest request);
	BookingResponse confirmBooking(Long bookingId);
	void cancelHold(Long bookingId);
	BookingResponse saveBooking(BookingRequest request);

	List<BookingResponse> getAllBookings();
	BookingResponse getBookingById(Long id);
	BookingResponse updateBooking(Long id, BookingRequest request);
	void deleteBooking(Long id);
	List<BookingResponse> getBookingsByUserId(Long userId);
}