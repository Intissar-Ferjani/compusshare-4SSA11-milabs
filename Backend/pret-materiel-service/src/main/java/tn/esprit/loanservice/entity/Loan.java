package tn.esprit.loanservice.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="loans", uniqueConstraints=@UniqueConstraint(name="uk_loan_exchange", columnNames="exchange_id"))
public class Loan {
    @Id @GeneratedValue(strategy=GenerationType.UUID) @Column(columnDefinition="char(36)")
    private UUID id;
    @Column(name="exchange_id", nullable=false, unique=true, columnDefinition="char(36)") private UUID exchangeId;
    @Column(name="listing_id", nullable=false, columnDefinition="char(36)") private String listingId;
    @Column(name="borrower_id", nullable=false, columnDefinition="char(36)") private UUID borrowerId;
    @Column(name="lender_id", nullable=false, columnDefinition="char(36)") private UUID lenderId;
    private LocalDate startDate;
    @Column(nullable=false) private LocalDate dueDate;
    private LocalDate returnedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private LoanStatus status=LoanStatus.ACTIVE;
    @OneToMany(mappedBy="loan", cascade=CascadeType.ALL, orphanRemoval=true)
    @OrderBy("createdAt ASC") private List<ConditionReport> reports=new ArrayList<>();
    @OneToMany(mappedBy="loan", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Reminder> reminders=new ArrayList<>();
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    protected Loan() {}
    public Loan(UUID exchangeId, String listingId, UUID borrowerId, UUID lenderId, LocalDate dueDate) {
        this.exchangeId=exchangeId; this.listingId=listingId; this.borrowerId=borrowerId;
        this.lenderId=lenderId; this.dueDate=dueDate; this.status=LoanStatus.ACTIVE;
    }
    public void markReturned() {
        if(status!=LoanStatus.ACTIVE && status!=LoanStatus.LATE) throw new IllegalStateException("Ce prêt est déjà retourné ou n'est pas actif.");
        returnedAt=LocalDate.now(); status=LoanStatus.RETURNED;
    }
    public boolean markLateIfDue(LocalDate today) {
        if(status==LoanStatus.ACTIVE && dueDate.isBefore(today)) { status=LoanStatus.LATE; return true; }
        return false;
    }
    public void addReport(ConditionReport report) { report.setLoan(this); reports.add(report); }
    public void addReminder(Reminder reminder) { reminder.setLoan(this); reminders.add(reminder); }
    public UUID getId(){return id;} public UUID getExchangeId(){return exchangeId;} public String getListingId(){return listingId;}
    public UUID getBorrowerId(){return borrowerId;} public UUID getLenderId(){return lenderId;} public LocalDate getStartDate(){return startDate;}
    public void setStartDate(LocalDate v){startDate=v;} public LocalDate getDueDate(){return dueDate;} public LocalDate getReturnedAt(){return returnedAt;}
    public LoanStatus getStatus(){return status;} public void setStatus(LoanStatus v){status=v;}
    public List<ConditionReport> getReports(){return reports;} public List<Reminder> getReminders(){return reminders;}
}
