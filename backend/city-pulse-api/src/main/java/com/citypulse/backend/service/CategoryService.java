package com.citypulse.backend.service;
import com.citypulse.backend.dto.*; import com.citypulse.backend.entity.Category; import com.citypulse.backend.exception.ResourceNotFoundException; import com.citypulse.backend.mapper.Mappers; import com.citypulse.backend.repository.CategoryRepository; import org.springframework.stereotype.Service; import java.util.*;
@Service
public class CategoryService {
 private final CategoryRepository repo; private final Mappers m;
 public CategoryService(CategoryRepository repo,Mappers m){this.repo=repo;this.m=m;}
 public List<CategoryDto> findAll(){return repo.findAll().stream().map(m::category).toList();}
 public CategoryDto findById(Long id){return m.category(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Catégorie introuvable")));}
 public CategoryDto create(CategoryRequest r){Category c=new Category(r.name(),r.description(),r.icon());return m.category(repo.save(c));}
 public CategoryDto update(Long id,CategoryRequest r){Category c=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Catégorie introuvable"));c.setName(r.name());c.setDescription(r.description());c.setIcon(r.icon());return m.category(repo.save(c));}
 public void delete(Long id){if(!repo.existsById(id))throw new ResourceNotFoundException("Catégorie introuvable");repo.deleteById(id);}
}
