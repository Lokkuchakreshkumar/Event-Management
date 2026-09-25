package com.klef.sdp.service;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.sdp.dto.EventRequest;
import com.klef.sdp.dto.EventResponse;
import com.klef.sdp.entity.Event;
import com.klef.sdp.exception.ResourceNotFoundException;
import com.klef.sdp.repository.EventRepository;

@Service
public class EventServiceImpl implements EventService {
	@Autowired
	private EventRepository repository;

	@Override
	public EventResponse saveEvent(EventRequest request) {
		Event event = Event.builder()
				.name(request.getName())
				.description(request.getDescription())
				.category(request.getCategory())
				.venue(request.getVenue())
				.date(request.getDate())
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

		event.setName(request.getName());
		event.setDescription(request.getDescription());
		event.setCategory(request.getCategory());
		event.setVenue(request.getVenue());
		event.setDate(request.getDate());
		event.setPrice(request.getPrice());
		int bookedSeats = event.getTotalSeats() - event.getAvailableSeats();
		if (request.getTotalSeats() < bookedSeats) {
			throw new IllegalArgumentException("Cannot reduce total seats to " + request.getTotalSeats() + " as " + bookedSeats + " seats are already booked.");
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
			throw new IllegalArgumentException("Booking rejected: Requested " + count + " seats, but only " + event.getAvailableSeats() + " seats are available.");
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
				.name(event.getName())
				.description(event.getDescription())
				.category(event.getCategory())
				.venue(event.getVenue())
				.date(event.getDate())
				.price(event.getPrice())
				.totalSeats(event.getTotalSeats())
				.availableSeats(event.getAvailableSeats())
				.createdAt(event.getCreatedAt())
				.updatedAt(event.getUpdatedAt())
				.build();
	}
}
