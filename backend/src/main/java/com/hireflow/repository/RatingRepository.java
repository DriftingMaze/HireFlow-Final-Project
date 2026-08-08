package com.hireflow.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hireflow.entities.Rating;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    boolean existsByProjectIdAndRaterId(Long projectId, Long raterId);

    Optional<Rating> findByProjectIdAndRaterId(Long projectId, Long raterId);

    List<Rating> findByRateeIdOrderByCreatedAtDesc(Long rateeId);

    List<Rating> findByRaterIdOrderByCreatedAtDesc(Long raterId);

    @Query("select avg(r.score) from Rating r where r.ratee.id = :userId")
    Double findAverageScoreForUser(@Param("userId") Long userId);

    long countByRateeId(Long rateeId);
}
