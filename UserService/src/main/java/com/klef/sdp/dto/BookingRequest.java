package com.klef.sdp.dto;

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
public class BookingRequest {
	@NotNull(message = "User ID is required")
	private Long userId;

	@NotNull(message = "Event ID is required")
	private Long eventId;

	@Positive(message = "Quantity must be positive")
	private int quantity;

	private Double totalAmount;
}