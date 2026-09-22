package com.klef.sdb.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BookingRequest {
	@NotNull(message = "User ID is required")
	private Long userId;

	@NotNull(message = "Event ID is required")
	private Long eventId;

	@Positive(message = "Quantity must be positive")
	private int quantity;

	@NotNull(message = "Total amount is required")
	@Positive(message = "Total amount must be positive")
	private Double totalAmount;
}
