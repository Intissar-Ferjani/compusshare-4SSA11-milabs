package org.example.campusshare.service;

import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Report;
import org.example.campusshare.repository.ReportRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final ReportRepository reportRepository;
    
    public Report createReport(Report report) {
        return reportRepository.save(report);
    }
    
    public List<Report> getAllReports() {
        return reportRepository.findAll();
    }
    
    public Optional<Report> getReportById(Long id) {
        return reportRepository.findById(id);
    }
    
    public Report updateReport(Long id, Report report) {
        report.setId(id);
        return reportRepository.save(report);
    }
    
    public void deleteReport(Long id) {
        reportRepository.deleteById(id);
    }
}
