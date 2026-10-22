package com.klef.sdp.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.sdp.entity.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
	List<Booking> findByUserId(Long userId);
	List<Booking> findByStatus(String status);
	List<Booking> findByStatusAndHoldExpiresAtBefore(String status, LocalDateTime time);
}