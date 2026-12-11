package org.example.campusshare.repository;

import org.example.campusshare.entity.ModerationAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModerationActionRepository extends JpaRepository<ModerationAction, Long> {
    List<ModerationAction> findByReportId(Long reportId);
    List<ModerationAction> findByAdminId(Long adminId);
}
