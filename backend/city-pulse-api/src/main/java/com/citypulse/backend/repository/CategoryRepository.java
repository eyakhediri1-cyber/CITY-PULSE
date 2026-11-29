package com.citypulse.backend.repository;
import com.citypulse.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoryRepository extends JpaRepository<Category,Long> {}
