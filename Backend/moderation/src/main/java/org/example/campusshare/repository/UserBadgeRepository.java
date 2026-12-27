package org.example.campusshare.repository;

import org.example.campusshare.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    boolean existsByUserIdAndBadgeId(Long userId, Long badgeId);
    List<UserBadge> findByUserId(Long userId);
    List<UserBadge> findByBadgeId(Long badgeId);
}
