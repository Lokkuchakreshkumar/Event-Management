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
public class PaymentResponse {
	private Long id;
	private Long bookingId;
	private Long userId;
	private Double amount;
	private String paymentMethod;
	private String transactionId;
	private String status;
	private LocalDateTime createdAt;
}