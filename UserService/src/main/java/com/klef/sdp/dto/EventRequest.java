package com.klef.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventRequest {
	@NotNull(message = "Event Manager ID is required")
	private Long eventManagerId;

	@NotBlank(message = "Name is required")
	private String name;

	@NotBlank(message = "Description is required")
	private String description;

	@NotBlank(message = "Category is required")
	private String category;

	@NotBlank(message = "Venue is required")
	private String venue;

	private String date;

	@NotBlank(message = "Start date is required")
	private String startDate;

	@NotBlank(message = "End date is required")
	private String endDate;

	@Positive(message = "Price must be positive")
	private Double price;

	@Positive(message = "Total seats must be positive")
	private int totalSeats;
}