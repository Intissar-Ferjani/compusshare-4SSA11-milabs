package tn.esprit.loanservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.loanservice.entity.Loan;
import tn.esprit.loanservice.entity.LoanStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface LoanRepository extends JpaRepository<Loan, UUID> {

    boolean existsByExchangeId(UUID exchangeId);

    @Query("select l from Loan l where (l.borrowerId = :userId or l.lenderId = :userId) and (:status is null or l.status = :status) order by l.dueDate asc")
    List<Loan> findMine(@Param("userId") UUID userId, @Param("status") LoanStatus status);

    // La modification est ici :
    @Query("SELECT l FROM Loan l WHERE l.status = :status AND l.dueDate < :date")
    List<Loan> findByStatusAndDueDateBefore(@Param("status") LoanStatus status, @Param("date") LocalDate date);

}