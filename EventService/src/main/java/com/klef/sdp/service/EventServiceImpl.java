package com.klef.sdp.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.sdp.client.UserClient;
import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.dto.UserResponse;
import com.klef.sdp.entity.Event;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.EventRepository;

@Service
public class EventServiceImpl implements EventService {
	@Autowired
	private EventRepository repository;

	@Autowired
	private UserClient userClient;

	@Override
	public EventResponse saveEvent(EventRequest request) {
		UserResponse manager = userClient.getUserById(request.getEventManagerId());
		if (manager == null) {
			throw new IllegalArgumentException("User not found with id: " + request.getEventManagerId());
		}
		String role = manager.getRole() != null ? manager.getRole().trim().toUpperCase() : "";
		if (!role.equals("EVENT_MANAGER") && !role.equals("ROLE_EVENT_MANAGER")
				&& !role.equals("ADMIN") && !role.equals("ROLE_ADMIN")) {
			throw new IllegalArgumentException("Action denied: User ID " + request.getEventManagerId()
					+ " does not have the EVENT_MANAGER or ADMIN role (current role: " + manager.getRole() + ").");
		}

		String displayDate = (request.getDate() != null && !request.getDate().isBlank())
				? request.getDate()
				: request.getStartDate();

		Event event = Event.builder()
				.eventManagerId(request.getEventManagerId())
				.name(request.getName())
				.description(request.getDescription())
				.category(request.getCategory())
				.venue(request.getVenue())
				.date(displayDate)
				.startDate(request.getStartDate())
				.endDate(request.getEndDate())
				.price(request.getPrice())
				.totalSeats(request.getTotalSeats())
				.availableSeats(request.getTotalSeats())
				.build();

		Event savedEvent = repository.save(event);
		return mapToResponse(savedEvent);
	}

	@Override
	public List<EventResponse> getAllEvents() {
		return repository.findAll()
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public EventResponse getEventById(Long id) {
		Event event = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));
		return mapToResponse(event);
	}

	@Override
	public List<EventResponse> getEventsByCategory(String category) {
		return repository.findByCategory(category)
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public Map<String, Long> getEventCountByCategory() {
		Map<String, Long> counts = new LinkedHashMap<>();
		for (Object[] row : repository.countEventsGroupByCategory()) {
			String category = (String) row[0];
			long count = ((Number) row[1]).longValue();
			counts.put(category, count);
		}
		return counts;
	}

	@Override
	public long getEventCountForCategory(String category) {
		return repository.countByCategoryIgnoreCase(category);
	}

	@Override
	public List<EventResponse> getEventsByVenue(String venue) {
		return repository.findByVenue(venue)
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}

	@Override
	public EventResponse updateEvent(Long id, EventRequest request) {
		Event event = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));

		if (request.getEventManagerId() != null) {
			UserResponse manager = userClient.getUserById(request.getEventManagerId());
			if (manager == null) {
				throw new IllegalArgumentException("User not found with id: " + request.getEventManagerId());
			}
			String role = manager.getRole() != null ? manager.getRole().trim().toUpperCase() : "";
			if (!role.equals("EVENT_MANAGER") && !role.equals("ROLE_EVENT_MANAGER")
					&& !role.equals("ADMIN") && !role.equals("ROLE_ADMIN")) {
				throw new IllegalArgumentException("Action denied: User ID " + request.getEventManagerId()
						+ " does not have the EVENT_MANAGER or ADMIN role.");
			}
			event.setEventManagerId(request.getEventManagerId());
		}

		event.setName(request.getName());
		event.setDescription(request.getDescription());
		event.setCategory(request.getCategory());
		event.setVenue(request.getVenue());
		if (request.getStartDate() != null) {
			event.setStartDate(request.getStartDate());
		}
		if (request.getEndDate() != null) {
			event.setEndDate(request.getEndDate());
		}
		if (request.getDate() != null) {
			event.setDate(request.getDate());
		} else if (request.getStartDate() != null) {
			event.setDate(request.getStartDate());
		}
		event.setPrice(request.getPrice());
		int bookedSeats = event.getTotalSeats() - event.getAvailableSeats();
		if (request.getTotalSeats() < bookedSeats) {
			throw new IllegalArgumentException("Cannot reduce total seats to " + request.getTotalSeats()
					+ " as " + bookedSeats + " seats are already booked.");
		}
		event.setAvailableSeats(request.getTotalSeats() - bookedSeats);
		event.setTotalSeats(request.getTotalSeats());

		Event updatedEvent = repository.save(event);
		return mapToResponse(updatedEvent);
	}

	@Override
	public void deleteEvent(Long id) {
		Event event = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));
		repository.delete(event);
	}

	@Override
	public EventResponse bookSeats(Long id, int count) {
		if (count <= 0) {
			throw new IllegalArgumentException("Requested seat count must be positive.");
		}
		Event event = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));

		if (event.getAvailableSeats() < count) {
			throw new IllegalArgumentException("Booking rejected: Requested " + count + " seats, but only "
					+ event.getAvailableSeats() + " seats are available.");
		}

		event.setAvailableSeats(event.getAvailableSeats() - count);
		Event updatedEvent = repository.save(event);
		return mapToResponse(updatedEvent);
	}

	@Override
	public EventResponse releaseSeats(Long id, int count) {
		if (count <= 0) {
			throw new IllegalArgumentException("Released seat count must be positive.");
		}
		Event event = repository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id : " + id));

		int newAvailable = Math.min(event.getTotalSeats(), event.getAvailableSeats() + count);
		event.setAvailableSeats(newAvailable);
		Event updatedEvent = repository.save(event);
		return mapToResponse(updatedEvent);
	}

	private EventResponse mapToResponse(Event event) {
		return EventResponse.builder()
				.id(event.getId())
				.eventManagerId(event.getEventManagerId())
				.name(event.getName())
				.description(event.getDescription())
				.category(event.getCategory())
				.venue(event.getVenue())
				.date(event.getDate())
				.startDate(event.getStartDate())
				.endDate(event.getEndDate())
				.price(event.getPrice())
				.totalSeats(event.getTotalSeats())
				.availableSeats(event.getAvailableSeats())
				.createdAt(event.getCreatedAt())
				.updatedAt(event.getUpdatedAt())
				.build();
	}
}