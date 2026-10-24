package com.klef.sdp.service;

import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;
import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.dto.LoginRequest;
import com.klef.sdp.dto.UserRequest;
import com.klef.sdp.dto.UserResponse;

public interface UserService {
	UserResponse saveUser(UserRequest request);
	List<UserResponse> getAllUsers();
	UserResponse getUserById(Long id);
	UserResponse updateUser(Long id, UserRequest request);
	void deleteUser(Long id);
	UserResponse userLogin(LoginRequest request);
	UserDetails loadUserByUsername(String username);

	// Event management via EventClient
	List<EventResponse> displayAllEvents();
	EventResponse getEventById(Long id);
	List<EventResponse> getEventsByCategory(String category);
	EventResponse saveEvent(EventRequest request);
	EventResponse updateEvent(Long id, EventRequest request);
	String deleteEvent(Long id);

	// Booking management via BookingClient
	List<BookingResponse> getBookingsByUserId(Long userId);
	BookingResponse getBookingById(Long id);
	List<BookingResponse> getAllBookings();
	BookingResponse updateBooking(Long id, BookingRequest request);
	String cancelBooking(Long id);
}