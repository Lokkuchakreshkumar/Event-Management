package com.klef.sdp.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.klef.sdp.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
	List<Event> findByCategory(String category);
	List<Event> findByVenue(String venue);
	long countByCategoryIgnoreCase(String category);

	@Query("SELECT e.category, COUNT(e) FROM Event e GROUP BY e.category ORDER BY e.category ASC")
	List<Object[]> countEventsGroupByCategory();
}
