package org.example.campusshare.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.campusshare.entity.Report;
import org.example.campusshare.enums.ReportStatus;
import org.example.campusshare.service.ReportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    
    @PostMapping
    public ResponseEntity<Report> createReport(@Valid @RequestBody Report report) {
        Report created = reportService.createReport(report);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @GetMapping
    public ResponseEntity<List<Report>> getAllReports() {
        List<Report> reports = reportService.getAllReports();
        return ResponseEntity.ok(reports);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Report> getReportById(@PathVariable Long id) {
        return reportService.getReportById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Report>> getReportsByStatus(@PathVariable ReportStatus status) {
        return ResponseEntity.ok(reportService.getReportsByStatus(status));
    }

    @GetMapping("/reporter/{reporterId}")
    public ResponseEntity<List<Report>> getReportsByReporterId(@PathVariable Long reporterId) {
        return ResponseEntity.ok(reportService.getReportsByReporterId(reporterId));
    }

    @GetMapping("/target/{targetId}")
    public ResponseEntity<List<Report>> getReportsByTargetId(@PathVariable Long targetId) {
        return ResponseEntity.ok(reportService.getReportsByTargetId(targetId));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id, @RequestBody Report report) {
        Report updated = reportService.updateReport(id, report);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }
}
