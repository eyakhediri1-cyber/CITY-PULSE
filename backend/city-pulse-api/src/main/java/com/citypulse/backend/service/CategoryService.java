package com.citypulse.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.citypulse.backend.dto.CategoryDto;
import com.citypulse.backend.dto.CategoryRequest;
import com.citypulse.backend.entity.Category;
import com.citypulse.backend.exception.BusinessException;
import com.citypulse.backend.exception.ResourceNotFoundException;
import com.citypulse.backend.mapper.Mappers;
import com.citypulse.backend.repository.ActivityRepository;
import com.citypulse.backend.repository.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository repository;
    private final ActivityRepository activities;
    private final Mappers mappers;

    public CategoryService(CategoryRepository repository, ActivityRepository activities, Mappers mappers) {
        this.repository = repository;
        this.activities = activities;
        this.mappers = mappers;
    }

    public List<CategoryDto> findAll() { return repository.findAll().stream().map(mappers::category).toList(); }
    public CategoryDto findById(Long id) { return mappers.category(repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable"))); }
    public CategoryDto create(CategoryRequest request) { return mappers.category(repository.save(new Category(request.name(), request.description(), request.icon()))); }
    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable"));
        category.setName(request.name()); category.setDescription(request.description()); category.setIcon(request.icon());
        return mappers.category(repository.save(category));
    }
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new ResourceNotFoundException("Catégorie introuvable");
        if (activities.existsByCategoryId(id)) throw new BusinessException("Impossible de supprimer une catégorie utilisée par des activités");
        repository.deleteById(id);
    }
}
