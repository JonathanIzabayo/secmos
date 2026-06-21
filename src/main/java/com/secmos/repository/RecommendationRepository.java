package com.secmos.repository;

import com.secmos.entity.Recommendation;
import com.secmos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByUserAndIsDismissedFalseOrderByGeneratedAtDesc(User user);
    List<Recommendation> findByUserOrderByGeneratedAtDesc(User user);
}