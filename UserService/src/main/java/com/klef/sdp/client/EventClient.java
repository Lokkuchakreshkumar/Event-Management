package com.klef.sdp.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;

import com.klef.sdp.configuration.FeignConfig;

@FeignClient(name = "event-service", configuration = FeignConfig.class)
public interface EventClient {

	@GetMapping("/event/displayall")
	List<EventResponse> getAllEvents();

	@GetMapping("/event/display/{id}")
	EventResponse getEventById(@PathVariable("id") Long id);

	@GetMapping("/event/displaybycategory/{category}")
	List<EventResponse> getEventsByCategory(@PathVariable("category") String category);

	@GetMapping("/event/countbycategory")
	Map<String, Long> getEventCountByCategory();

	@GetMapping("/event/countbycategory/{category}")
	long getEventCountForCategory(@PathVariable("category") String category);

	@PostMapping("/event/add")
	EventResponse saveEvent(@RequestBody EventRequest request);

	@PutMapping("/event/update/{id}")
	EventResponse updateEvent(@PathVariable("id") Long id, @RequestBody EventRequest request);

	@DeleteMapping("/event/delete/{id}")
	String deleteEvent(@PathVariable("id") Long id);
}