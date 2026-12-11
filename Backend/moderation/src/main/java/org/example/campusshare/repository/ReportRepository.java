package org.example.campusshare.repository;

import org.example.campusshare.entity.Report;
import org.example.campusshare.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByStatus(ReportStatus status);
    List<Report> findByReporterId(Long reporterId);
    List<Report> findByTargetId(Long targetId);
    long countByTargetIdAndTargetType(Long targetId, String targetType);
}
