package com.klef.sdb.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class EventRequest {
	@NotBlank(message = "Name is required")
	private String name;

	@NotBlank(message = "Description is required")
	private String description;

	@NotBlank(message = "Category is required")
	private String category;

	@NotBlank(message = "Venue is required")
	private String venue;

	@NotBlank(message = "Date is required")
	private String date;

	@Positive(message = "Price must be positive")
	private Double price;

	@PositiveOrZero(message = "Quantity should be zero or positive")
	private int quantity;
}
