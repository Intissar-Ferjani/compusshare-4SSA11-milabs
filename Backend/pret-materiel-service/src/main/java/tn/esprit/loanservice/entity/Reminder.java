package tn.esprit.loanservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name="reminders")
public class Reminder {
    @Id @GeneratedValue(strategy=GenerationType.UUID) @Column(columnDefinition="char(36)") private UUID id;
    @Column(nullable=false) private LocalDateTime sendAt;
    @Column(nullable=false) private boolean sent=false;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="loan_id",nullable=false) private Loan loan;
    protected Reminder() {}
    public Reminder(LocalDateTime sendAt){this.sendAt=sendAt;}
    public UUID getId(){return id;} public LocalDateTime getSendAt(){return sendAt;} public boolean isSent(){return sent;}
    public Loan getLoan(){return loan;} public void setLoan(Loan loan){this.loan=loan;} public void markSent(){sent=true;}
}
