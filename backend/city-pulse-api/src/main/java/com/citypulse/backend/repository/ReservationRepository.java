package com.citypulse.backend.repository;
import com.citypulse.backend.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ReservationRepository extends JpaRepository<Reservation,Long> { Optional<Reservation> findByReservationReference(String reference); }
