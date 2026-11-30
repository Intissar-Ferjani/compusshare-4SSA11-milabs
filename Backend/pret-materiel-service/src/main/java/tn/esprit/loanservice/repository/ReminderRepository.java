package tn.esprit.loanservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.loanservice.entity.Reminder;
import tn.esprit.loanservice.entity.LoanStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder,UUID> {
    List<Reminder> findBySentFalseAndSendAtLessThanEqualAndLoan_StatusIn(LocalDateTime now,List<LoanStatus> statuses);
}
