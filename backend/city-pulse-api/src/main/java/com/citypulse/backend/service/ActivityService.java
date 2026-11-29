package com.citypulse.backend.service;
import com.citypulse.backend.dto.*; import com.citypulse.backend.entity.*; import com.citypulse.backend.exception.*; import com.citypulse.backend.mapper.Mappers; import com.citypulse.backend.repository.*; import org.springframework.data.domain.*; import org.springframework.stereotype.Service;
@Service
public class ActivityService {
 private final ActivityRepository repo; private final CategoryRepository categories; private final Mappers m;
 public ActivityService(ActivityRepository repo,CategoryRepository categories,Mappers m){this.repo=repo;this.categories=categories;this.m=m;}
 public Page<ActivityDto> findAll(Pageable p){return repo.findAll(p).map(m::activity);}
 public ActivityDto findById(Long id){return m.activity(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Activité introuvable")));}
 public Page<ActivityDto> search(String q,Pageable p){return repo.search(q==null?"":q,p).map(m::activity);}
 public Page<ActivityDto> byCategory(Long id,Pageable p){return repo.findByCategoryId(id,p).map(m::activity);}
 public ActivityDto create(ActivityRequest r){Category c=categories.findById(r.categoryId()).orElseThrow(()->new ResourceNotFoundException("Catégorie introuvable"));Activity a=new Activity();apply(a,r,c);a.setAvailablePlaces(r.capacity());return m.activity(repo.save(a));}
 public ActivityDto update(Long id,ActivityRequest r){Activity a=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Activité introuvable"));Category c=categories.findById(r.categoryId()).orElseThrow(()->new ResourceNotFoundException("Catégorie introuvable"));int sold=a.getCapacity()-a.getAvailablePlaces();apply(a,r,c);a.setAvailablePlaces(Math.max(0,r.capacity()-sold));if(a.getAvailablePlaces()>a.getCapacity())throw new BusinessException("Places disponibles invalides");return m.activity(repo.save(a));}
 private void apply(Activity a,ActivityRequest r,Category c){if(r.endDate().isBefore(r.startDate()))throw new BusinessException("La date de fin doit suivre la date de début");a.setTitle(r.title());a.setDescription(r.description());a.setLocation(r.location());a.setAddress(r.address());a.setLatitude(r.latitude());a.setLongitude(r.longitude());a.setStartDate(r.startDate());a.setEndDate(r.endDate());a.setPrice(r.price());a.setCapacity(r.capacity());a.setImageUrl(r.imageUrl());a.setCategory(c);}
 public void delete(Long id){if(!repo.existsById(id))throw new ResourceNotFoundException("Activité introuvable");repo.deleteById(id);}
}
