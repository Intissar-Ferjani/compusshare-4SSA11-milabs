package tn.esprit.loanservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.loanservice.entity.ConditionReport;
import java.util.List;
import java.util.UUID;

public interface ConditionReportRepository extends JpaRepository<ConditionReport,UUID> { List<ConditionReport> findByLoanIdOrderByCreatedAtAsc(UUID loanId); }
