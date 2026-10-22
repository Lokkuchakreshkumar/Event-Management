package com.klef.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.klef.sdp.configuration.FeignConfig;
import com.klef.sdp.dto.EventResponse;

@FeignClient(name = "EventService", url = "${event.service.url:http://localhost:2007}", configuration = FeignConfig.class)
public interface EventClient {

	@GetMapping("/event/display/{id}")
	EventResponse getEventById(@PathVariable("id") Long id);

	@PutMapping("/event/book-seats/{id}/{count}")
	EventResponse bookSeats(@PathVariable("id") Long id, @PathVariable("count") int count);

	@PutMapping("/event/release-seats/{id}/{count}")
	EventResponse releaseSeats(@PathVariable("id") Long id, @PathVariable("count") int count);
}