package com.klef.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.sdp.dto.BookingRequest;
import com.klef.sdp.dto.BookingResponse;

import com.klef.sdp.configuration.FeignConfig;

@FeignClient(name = "BookingService", url = "${booking.service.url:http://localhost:2006}", configuration = FeignConfig.class)
public interface BookingClient {

	@GetMapping("/booking/displaybyuser")
	List<BookingResponse> getBookingsByUserId(@RequestParam("userId") Long userId);

	@GetMapping("/booking/display/{id}")
	BookingResponse getBookingById(@PathVariable("id") Long id);

	@GetMapping("/booking/displayall")
	List<BookingResponse> getAllBookings();

	@PutMapping("/booking/update/{id}")
	BookingResponse updateBooking(@PathVariable("id") Long id, @RequestBody BookingRequest request);

	@PutMapping("/booking/cancel/{id}")
	String cancelBooking(@PathVariable("id") Long id);
}