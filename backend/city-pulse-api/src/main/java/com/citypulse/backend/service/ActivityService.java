package com.citypulse.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.citypulse.backend.dto.ActivityDto;
import com.citypulse.backend.dto.ActivityRequest;
import com.citypulse.backend.entity.Activity;
import com.citypulse.backend.entity.Category;
import com.citypulse.backend.exception.BusinessException;
import com.citypulse.backend.exception.ResourceNotFoundException;
import com.citypulse.backend.mapper.Mappers;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.CategoryRepository;
import com.citypulse.backend.repository.ReservationRepository;

@Service
public class ActivityService {
    private final ActivityRepository repository;
    private final CategoryRepository categories;
    private final ReservationRepository reservations;
    private final Mappers mappers;

    public ActivityService(ActivityRepository repository, CategoryRepository categories,
                           ReservationRepository reservations, Mappers mappers) {
        this.repository = repository;
        this.categories = categories;
        this.reservations = reservations;
        this.mappers = mappers;
    }

    public Page<ActivityDto> findAll(Pageable pageable) { return repository.findAll(pageable).map(mappers::activity); }
    public ActivityDto findById(Long id) { return mappers.activity(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Activité introuvable"))); }
    public Page<ActivityDto> search(String query, Pageable pageable) { return repository.search(query == null ? "" : query, pageable).map(mappers::activity); }
    public Page<ActivityDto> byCategory(Long id, Pageable pageable) { return repository.findByCategoryId(id, pageable).map(mappers::activity); }

    public ActivityDto create(ActivityRequest request) {
        Category category = categories.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable"));
        Activity activity = new Activity();
        apply(activity, request, category);
        activity.setAvailablePlaces(request.capacity());
        return mappers.activity(repository.save(activity));
    }

    public ActivityDto update(Long id, ActivityRequest request) {
        Activity activity = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Activité introuvable"));
        Category category = categories.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable"));
        int reservedPlaces = activity.getCapacity() - activity.getAvailablePlaces();
        apply(activity, request, category);
        activity.setAvailablePlaces(request.capacity() - reservedPlaces);
        if (activity.getAvailablePlaces() < 0) throw new BusinessException("La capacité ne peut pas être inférieure aux places déjà réservées");
        return mappers.activity(repository.save(activity));
    }

    private void apply(Activity activity, ActivityRequest request, Category category) {
        if (request.endDate().isBefore(request.startDate())) throw new BusinessException("La date de fin doit suivre la date de début");
        activity.setTitle(request.title());
        activity.setDescription(request.description());
        activity.setLocation(request.location());
        activity.setAddress(request.address());
        activity.setLatitude(request.latitude());
        activity.setLongitude(request.longitude());
        activity.setStartDate(request.startDate());
        activity.setEndDate(request.endDate());
        activity.setPrice(request.price());
        activity.setCapacity(request.capacity());
        activity.setImageUrl(request.imageUrl());
        activity.setCategory(category);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Activité introuvable");
        if (reservations.existsByActivityId(id)) throw new BusinessException("Impossible de supprimer une activité avec des réservations");
        repository.deleteById(id);
    }
}
