package com.citypulse.backend.rest;
import com.citypulse.backend.dto.*; import com.citypulse.backend.service.ActivityService; import jakarta.validation.Valid; import org.springframework.data.domain.*; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/activities") @CrossOrigin(origins="*")
public class ActivityController {
 private final ActivityService service; public ActivityController(ActivityService service){this.service=service;}
 @GetMapping public Page<ActivityDto> all(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="12")int size,@RequestParam(defaultValue="startDate")String sort){return service.findAll(PageRequest.of(page,size,Sort.by(sort)));}
 @GetMapping("/{id}") public ActivityDto one(@PathVariable Long id){return service.findById(id);}
 @GetMapping("/search") public Page<ActivityDto> search(@RequestParam(defaultValue="")String q,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="12")int size){return service.search(q,PageRequest.of(page,size));}
 @GetMapping("/category/{categoryId}") public Page<ActivityDto> category(@PathVariable Long categoryId,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="12")int size){return service.byCategory(categoryId,PageRequest.of(page,size));}
 @PostMapping public ResponseEntity<ActivityDto> create(@Valid @RequestBody ActivityRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @PutMapping("/{id}") public ActivityDto update(@PathVariable Long id,@Valid @RequestBody ActivityRequest r){return service.update(id,r);}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){service.delete(id);return ResponseEntity.noContent().build();}
}
