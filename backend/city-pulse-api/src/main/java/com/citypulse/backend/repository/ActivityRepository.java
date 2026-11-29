package com.citypulse.backend.repository;
import com.citypulse.backend.entity.Activity;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface ActivityRepository extends JpaRepository<Activity,Long> {
    Page<Activity> findByCategoryId(Long categoryId, Pageable pageable);
    @Query("select a from Activity a where lower(a.title) like lower(concat('%',:q,'%')) or lower(a.location) like lower(concat('%',:q,'%'))")
    Page<Activity> search(@Param("q") String q, Pageable pageable);
}
