package com.citypulse.backend.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.citypulse.backend.dto.ReservationDto;
import com.citypulse.backend.dto.ReservationRequest;
import com.citypulse.backend.entity.Activity;
import com.citypulse.backend.entity.Reservation;
import com.citypulse.backend.entity.User;
import com.citypulse.backend.exception.BusinessException;
import com.citypulse.backend.exception.ResourceNotFoundException;
import com.citypulse.backend.mapper.Mappers;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.ReservationRepository;
import com.citypulse.backend.repository.UserRepository;

@Service
public class ReservationService {
    private final ReservationRepository repository;
    private final ActivityRepository activities;
    private final UserRepository users;
    private final Mappers mappers;

    public ReservationService(ReservationRepository repository, ActivityRepository activities,
                              UserRepository users, Mappers mappers) {
        this.repository = repository;
        this.activities = activities;
        this.users = users;
        this.mappers = mappers;
    }

    public Page<ReservationDto> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mappers::reservation);
    }

    public ReservationDto findById(Long id) {
        Reservation reservation = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));
        return mappers.reservation(reservation);
    }

    public Reservation findEntityByReference(String reference) {
        return repository.findByReservationReference(reference)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));
    }

    @Transactional
    public ReservationDto create(ReservationRequest request) {
        User user = users.findById(request.userId())
            .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        Activity activity = activities.findById(request.activityId())
            .orElseThrow(() -> new ResourceNotFoundException("Activité introuvable"));
        if (request.numberOfPlaces() > activity.getAvailablePlaces()) {
            throw new BusinessException("Nombre de places insuffisant");
        }

        activity.setAvailablePlaces(activity.getAvailablePlaces() - request.numberOfPlaces());
        activities.save(activity);

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setActivity(activity);
        reservation.setNumberOfPlaces(request.numberOfPlaces());
        reservation.setTotalPrice(activity.getPrice().multiply(BigDecimal.valueOf(request.numberOfPlaces())));
        reservation.setReservationReference("CP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return mappers.reservation(repository.save(reservation));
    }

    @Transactional
    public ReservationDto cancel(Long id) {
        Reservation reservation = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));
        if (reservation.getStatus() == Reservation.Status.CANCELLED) {
            throw new BusinessException("Réservation déjà annulée");
        }
        reservation.setStatus(Reservation.Status.CANCELLED);
        Activity activity = reservation.getActivity();
        activity.setAvailablePlaces(Math.min(activity.getCapacity(),
            activity.getAvailablePlaces() + reservation.getNumberOfPlaces()));
        activities.save(activity);
        return mappers.reservation(repository.save(reservation));
    }

    @Transactional
    public ReservationDto cancelByReference(String reference) {
        Reservation reservation = findEntityByReference(reference);
        if (reservation.getStatus() == Reservation.Status.CANCELLED) {
            throw new BusinessException("Réservation déjà annulée");
        }
        reservation.setStatus(Reservation.Status.CANCELLED);
        Activity activity = reservation.getActivity();
        activity.setAvailablePlaces(Math.min(activity.getCapacity(),
            activity.getAvailablePlaces() + reservation.getNumberOfPlaces()));
        activities.save(activity);
        return mappers.reservation(repository.save(reservation));
    }

    public boolean checkAvailability(Long activityId, int places) {
        Activity activity = activities.findById(activityId)
            .orElseThrow(() -> new ResourceNotFoundException("Activité introuvable"));
        return places > 0 && places <= activity.getAvailablePlaces();
    }
}
