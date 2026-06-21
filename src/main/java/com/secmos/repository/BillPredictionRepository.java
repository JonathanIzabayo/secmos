package com.secmos.repository;

import com.secmos.entity.BillPrediction;
import com.secmos.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BillPredictionRepository extends JpaRepository<BillPrediction, Long> {
    Optional<BillPrediction> findByUserAndPredictionMonth(User user, String month);
}