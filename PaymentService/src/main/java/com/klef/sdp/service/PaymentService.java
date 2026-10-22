package com.klef.sdp.service;

import java.util.List;
import com.klef.sdp.dto.PaymentRequest;
import com.klef.sdp.dto.PaymentResponse;

public interface PaymentService {
	PaymentResponse processPayment(PaymentRequest request);
	PaymentResponse getPaymentById(Long id);
	PaymentResponse getPaymentByBookingId(Long bookingId);
	List<PaymentResponse> getPaymentsByUserId(Long userId);
	List<PaymentResponse> getAllPayments();
}