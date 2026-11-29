package com.citypulse.backend.rest;
import org.springframework.data.domain.Page;
 import org.springframework.data.domain.PageRequest;
 import org.springframework.data.domain.Sort;
 import org.springframework.http.HttpStatus;
 import org.springframework.http.ResponseEntity;
 import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.citypulse.backend.dto.ActivityDto;
import com.citypulse.backend.dto.ActivityRequest;
import com.citypulse.backend.service.ActivityService;

import jakarta.validation.Valid;
@RestController @RequestMapping("/api/activities") @CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
public class ActivityController {
 private final ActivityService service; public ActivityController(ActivityService service){this.service=service;}
 @GetMapping public Page<ActivityDto> all(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="12")int size,@RequestParam(defaultValue="startDate")String sort){return service.findAll(PageRequest.of(page,size,Sort.by(sort)));}
 @GetMapping("/{id}") public ActivityDto one(@PathVariable Long id){return service.findById(id);}
 @GetMapping("/search") public Page<ActivityDto> search(@RequestParam(defaultValue="")String q,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="12")int size){return service.search(q,PageRequest.of(page,size));}
 @GetMapping("/category/{categoryId}") public Page<ActivityDto> category(@PathVariable Long categoryId,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="12")int size){return service.byCategory(categoryId,PageRequest.of(page,size));}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<ActivityDto> create(@Valid @RequestBody ActivityRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ActivityDto update(@PathVariable Long id,@Valid @RequestBody ActivityRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
