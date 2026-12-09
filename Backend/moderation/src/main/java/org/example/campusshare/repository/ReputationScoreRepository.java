package org.example.campusshare.repository;

import org.example.campusshare.entity.ReputationScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReputationScoreRepository extends JpaRepository<ReputationScore, Long> {
}
