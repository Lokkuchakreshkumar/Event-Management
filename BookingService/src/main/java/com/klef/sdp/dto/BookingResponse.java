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
public class BookingResponse {
	private Long id;
	private Long userId;
	private Long eventId;
	private int quantity;
	private Double totalAmount;
	private String status;
	private LocalDateTime holdExpiresAt;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}