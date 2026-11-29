package com.citypulse.backend.rest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.citypulse.backend.dto.ReservationDto;
import com.citypulse.backend.dto.ReservationRequest;
import com.citypulse.backend.dto.ReservationStatusRequest;
import com.citypulse.backend.service.ReservationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
public class ReservationController {
    private final ReservationService service;

    public ReservationController(ReservationService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<ReservationDto> all(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "12") int size) {
        return service.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/me")
    public Page<ReservationDto> mine(Authentication authentication,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "12") int size) {
        return service.findByUserEmail(authentication.getName(), PageRequest.of(page, size));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<ReservationDto> byUser(@PathVariable Long userId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "12") int size) {
        return service.findByUser(userId, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public ReservationDto one(@PathVariable Long id, Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return service.findByIdForUser(id, authentication.getName(), admin);
    }

    @PostMapping
    public ResponseEntity<ReservationDto> create(@Valid @RequestBody ReservationRequest request,
                                                 Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(authentication.getName(), request));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ReservationDto updateStatus(@PathVariable Long id,
                                       @Valid @RequestBody ReservationStatusRequest request) {
        return service.updateStatus(id, request);
    }

    @PutMapping("/{id}/cancel")
    public ReservationDto cancel(@PathVariable Long id, Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return service.cancelForUser(id, authentication.getName(), admin);
    }
}
