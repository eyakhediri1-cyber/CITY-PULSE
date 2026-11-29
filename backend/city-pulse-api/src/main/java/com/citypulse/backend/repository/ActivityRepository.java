package com.citypulse.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.citypulse.backend.entity.Activity;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    Page<Activity> findByCategoryId(Long categoryId, Pageable pageable);
    boolean existsByCategoryId(Long categoryId);

    @Query("select a from Activity a where lower(a.title) like lower(concat('%',:q,'%')) or lower(a.location) like lower(concat('%',:q,'%'))")
    Page<Activity> search(@Param("q") String q, Pageable pageable);
}
