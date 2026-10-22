package com.klef.sdp.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventResponse {
	private Long id;
	private Long eventManagerId;
	private String name;
	private String description;
	private String category;
	private String venue;
	private String date;
	private String startDate;
	private String endDate;
	private Double price;
	private int totalSeats;
	private int availableSeats;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}