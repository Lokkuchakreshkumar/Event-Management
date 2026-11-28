package com.klef.sdp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.klef.sdp.service.EventService;

@SpringBootTest
class EventServiceApplicationTests {

	@Autowired
	private EventService eventService;

	@Test
	void contextLoads() {
	}

	@Test
	void testEventCountByCategory() {
		Map<String, Long> counts = eventService.getEventCountByCategory();
		assertNotNull(counts);
		System.out.println("Event counts by category: " + counts);
		for (Map.Entry<String, Long> entry : counts.entrySet()) {
			long singleCount = eventService.getEventCountForCategory(entry.getKey());
			assertEquals(true, singleCount >= entry.getValue());
		}
	}

}
