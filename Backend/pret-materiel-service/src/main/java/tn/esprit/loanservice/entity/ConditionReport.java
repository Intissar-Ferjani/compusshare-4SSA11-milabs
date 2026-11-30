package tn.esprit.loanservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name="condition_reports")
public class ConditionReport {
    @Id @GeneratedValue(strategy=GenerationType.UUID) @Column(columnDefinition="char(36)") private UUID id;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=10) private ReportPhase phase;
    @Column(length=1000) private String notes;
    @Column(length=2048) private String photoUrl;
    @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="loan_id", nullable=false) private Loan loan;
    protected ConditionReport() {}
    public ConditionReport(ReportPhase phase,String notes,String photoUrl){this.phase=phase;this.notes=notes;this.photoUrl=photoUrl;}
    public UUID getId(){return id;} public ReportPhase getPhase(){return phase;} public String getNotes(){return notes;}
    public String getPhotoUrl(){return photoUrl;} public LocalDateTime getCreatedAt(){return createdAt;} public Loan getLoan(){return loan;}
    public void setLoan(Loan loan){this.loan=loan;}
}
