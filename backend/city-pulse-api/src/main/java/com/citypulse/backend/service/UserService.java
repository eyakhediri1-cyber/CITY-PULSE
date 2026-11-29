package com.citypulse.backend.service;
import com.citypulse.backend.dto.*; import com.citypulse.backend.entity.User; import com.citypulse.backend.exception.*; import com.citypulse.backend.mapper.Mappers; import com.citypulse.backend.repository.UserRepository; import org.springframework.stereotype.Service;
@Service
public class UserService {
 private final UserRepository repo; private final Mappers m;
 public UserService(UserRepository repo,Mappers m){this.repo=repo;this.m=m;}
 public UserDto register(UserRegistrationRequest r){if(repo.findByEmail(r.email()).isPresent())throw new BusinessException("Cet email est déjà enregistré");User u=new User();u.setFirstName(r.firstName());u.setLastName(r.lastName());u.setEmail(r.email());u.setPassword(r.password());return m.user(repo.save(u));}
 public UserDto findById(Long id){return m.user(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Utilisateur introuvable")));}
}
