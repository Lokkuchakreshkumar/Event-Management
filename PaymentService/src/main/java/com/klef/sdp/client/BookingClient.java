package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.klef.sdp.configuration.FeignConfig;
import com.klef.sdp.dto.BookingResponse;

@FeignClient(name = "BookingService", url = "${booking.service.url:http://localhost:2006}", configuration = FeignConfig.class)
public interface BookingClient {

	@GetMapping("/booking/display/{id}")
	BookingResponse getBookingById(@PathVariable("id") Long id);

	@PutMapping("/booking/confirm/{id}")
	BookingResponse confirmBooking(@PathVariable("id") Long id);

	@PutMapping("/booking/cancel/{id}")
	String cancelHold(@PathVariable("id") Long id);
}