package com.klef.sdb.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.klef.sdb.dto.EventResponse;

@FeignClient(name = "EventService")
public interface EventClient {
	@GetMapping("event/displayall")
	List<EventResponse> getAllEvents();
}
