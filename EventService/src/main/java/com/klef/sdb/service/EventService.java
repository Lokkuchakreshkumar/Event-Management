package com.klef.sdb.service;

import java.util.List;
import com.klef.sdb.dto.EventRequest;
import com.klef.sdb.dto.EventResponse;

public interface EventService {
	EventResponse saveEvent(EventRequest request);
	List<EventResponse> getAllEvents();
	EventResponse getEventById(Long id);
	List<EventResponse> getEventsByCategory(String category);
	List<EventResponse> getEventsByVenue(String venue);
	EventResponse updateEvent(Long id, EventRequest request);
	void deleteEvent(Long id);
	EventResponse bookSeats(Long id, int count);
	EventResponse releaseSeats(Long id, int count);
}
