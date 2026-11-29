package com.citypulse.backend.rest;
import com.citypulse.backend.dto.*; import com.citypulse.backend.service.UserService; import jakarta.validation.Valid; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/users") @CrossOrigin(origins="*")
public class UserController{private final UserService s;public UserController(UserService s){this.s=s;}@PostMapping("/register") public ResponseEntity<UserDto> register(@Valid @RequestBody UserRegistrationRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(s.register(r));}@GetMapping("/{id}") public UserDto one(@PathVariable Long id){return s.findById(id);}}
