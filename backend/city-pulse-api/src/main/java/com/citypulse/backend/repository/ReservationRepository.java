package com.citypulse.backend.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.citypulse.backend.entity.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    Optional<Reservation> findByReservationReference(String reference);
    Page<Reservation> findByUserId(Long userId, Pageable pageable);
    boolean existsByActivityId(Long activityId);
}
