package tn.esprit.loanservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import tn.esprit.loanservice.dto.ConditionReportDetailsRequest;
import tn.esprit.loanservice.dto.ConditionReportRequest;
import tn.esprit.loanservice.dto.CreateLoanRequest;
import tn.esprit.loanservice.dto.LoanDetailsResponse;
import tn.esprit.loanservice.dto.LoanResponse;
import tn.esprit.loanservice.entity.*;
import tn.esprit.loanservice.exception.BadRequestException;
import tn.esprit.loanservice.exception.ForbiddenException;
import tn.esprit.loanservice.exception.ResourceNotFoundException;
import tn.esprit.loanservice.mapper.LoanMapper;
import tn.esprit.loanservice.producer.LoanProducer;
import tn.esprit.loanservice.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class LoanService {

    private final LoanRepository loans;
    private final ReminderRepository reminders;
    private final ConditionReportRepository reports;
    private final LoanMapper mapper;
    private final LoanProducer loanProducer;
    private final RemoteDataService remoteData;
    private final TransactionTemplate transaction;
    private final int defaultDurationDays;
    private final int reminderDaysBeforeDue;

    public LoanService(LoanRepository loans, ReminderRepository reminders, ConditionReportRepository reports,
                       LoanMapper mapper, LoanProducer loanProducer,
                       RemoteDataService remoteData, TransactionTemplate transaction,
                       @Value("${campusshare.loan.default-duration-days}") int defaultDurationDays,
                       @Value("${campusshare.loan.reminder-days-before-due}") int reminderDaysBeforeDue) {
        this.loans = loans;
        this.reminders = reminders;
        this.reports = reports;
        this.mapper = mapper;
        this.loanProducer = loanProducer;
        this.remoteData = remoteData;
        this.transaction = transaction;
        this.defaultDurationDays = defaultDurationDays;
        this.reminderDaysBeforeDue = reminderDaysBeforeDue;
    }

    /** Les appels distants sont faits avant la transaction, pour ne pas bloquer une connexion MySQL. */
    public LoanResponse create(CreateLoanRequest dto, UUID requesterId) {
        if (dto.borrowerId().equals(dto.lenderId())) {
            throw new BadRequestException("L'emprunteur et le prêteur doivent être deux utilisateurs différents.");
        }
        if (!requesterId.equals(dto.borrowerId()) && !requesterId.equals(dto.lenderId())) {
            throw new BadRequestException("Le demandeur doit être l'emprunteur ou le prêteur.");
        }
        if (loans.existsByExchangeId(dto.exchangeId())) {
            throw new IllegalStateException("Un prêt existe déjà pour cet échange.");
        }
        LocalDate due = dto.dueDate() == null ? LocalDate.now().plusDays(defaultDurationDays) : dto.dueDate();
        if (!due.isAfter(LocalDate.now())) {
            throw new BadRequestException("La date de retour doit être postérieure à aujourd'hui.");
        }
        remoteData.checkLoanAllowed(dto.listingId(), dto.borrowerId(), dto.lenderId());
        return transaction.execute(status -> save(dto, due));
    }

    private LoanResponse save(CreateLoanRequest dto, LocalDate due) {
        Loan loan = mapper.toEntity(dto, due);
        loan.addReminder(new Reminder(due.minusDays(reminderDaysBeforeDue).atTime(LocalTime.of(9, 0))));
        Loan saved = loans.save(loan);

        publishAfterCommit("LoanCreated | Nouveau prêt pour l'offre " + saved.getListingId()
                + " : loanId=" + saved.getId()
                + ", exchangeId=" + saved.getExchangeId()
                + ", borrowerId=" + saved.getBorrowerId()
                + ", lenderId=" + saved.getLenderId()
                + ", dueDate=" + saved.getDueDate());

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Loan getForParticipant(UUID id, UUID userId) {
        Loan l = loans.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prêt introuvable : " + id));
        checkParticipant(l, userId);
        return l;
    }

    /** Prêt enrichi : 1 appel à catalogue et 2 appels à user-service. */
    public LoanDetailsResponse getDetails(UUID id, UUID userId) {
        Loan l = getForParticipant(id, userId);
        return new LoanDetailsResponse(mapper.toResponse(l), remoteData.findListing(l.getListingId()),
                remoteData.findUser(l.getBorrowerId()), remoteData.findUser(l.getLenderId()));
    }

    @Transactional(readOnly = true)
    public List<Loan> myLoans(UUID userId, LoanStatus status) {
        return loans.findMine(userId, status);
    }

    @Transactional
    public Loan handover(UUID id, UUID userId, ConditionReportDetailsRequest details) {
        Loan l = getForParticipant(id, userId);
        if (!l.getLenderId().equals(userId)) {
            throw new ForbiddenException("Seul le prêteur peut enregistrer la remise du matériel.");
        }
        if (l.getStatus() != LoanStatus.ACTIVE || l.getStartDate() != null) {
            throw new IllegalStateException("La remise du matériel a déjà été enregistrée.");
        }
        l.setStartDate(LocalDate.now());
        if (details != null) {
            l.addReport(new ConditionReport(ReportPhase.BEFORE, details.notes(), details.photoUrl()));
        }
        Loan saved = loans.save(l);

        // LoanStarted : Catalogue + Notification
        publishToCatalogueAndNotification("LoanStarted | listingId=" + saved.getListingId()
                + ", loanId=" + saved.getId()
                + ", dueDate=" + saved.getDueDate()
                + ", borrowerId=" + saved.getBorrowerId());

        return saved;
    }

    @Transactional
    public Loan markReturned(UUID id, UUID userId, ConditionReportDetailsRequest details) {
        Loan l = getForParticipant(id, userId);
        if (!l.getBorrowerId().equals(userId)) {
            throw new ForbiddenException("Seul l'emprunteur peut confirmer le retour du matériel.");
        }
        if (l.getStartDate() == null) {
            throw new IllegalStateException("La remise du matériel doit être enregistrée avant son retour.");
        }
        l.markReturned();
        if (details != null) {
            l.addReport(new ConditionReport(ReportPhase.AFTER, details.notes(), details.photoUrl()));
        }
        Loan saved = loans.save(l);

        // LoanReturned : Catalogue + Notification
        publishToCatalogueAndNotification("LoanReturned | listingId=" + saved.getListingId()
                + ", loanId=" + saved.getId()
                + ", lenderId=" + saved.getLenderId());

        return saved;
    }

    @Transactional
    public ConditionReport addReport(UUID id, UUID userId, ConditionReportRequest request) {
        Loan l = getForParticipant(id, userId);
        if (l.getStatus() == LoanStatus.RETURNED && request.phase() != ReportPhase.AFTER) {
            throw new IllegalStateException("Après le retour, seul un rapport AFTER est autorisé.");
        }
        if (request.phase() == ReportPhase.AFTER && l.getStatus() != LoanStatus.RETURNED) {
            throw new IllegalStateException("Le rapport AFTER ne peut être ajouté qu'après le retour du matériel.");
        }
        if (request.phase() == ReportPhase.BEFORE && l.getStartDate() != null) {
            throw new IllegalStateException("Le rapport BEFORE doit être ajouté avant la remise du matériel.");
        }
        ConditionReport r = new ConditionReport(request.phase(), request.notes(), request.photoUrl());
        l.addReport(r);
        loans.save(l);
        return r;
    }

    @Transactional(readOnly = true)
    public List<ConditionReport> getReports(UUID id, UUID userId) {
        getForParticipant(id, userId);
        return reports.findByLoanIdOrderByCreatedAtAsc(id);
    }

    @Transactional
    public int markLateLoans() {
        List<Loan> due = loans.findByStatusAndDueDateBefore(LoanStatus.ACTIVE, LocalDate.now());
        int changed = 0;
        for (Loan l : due) {
            if (l.getStartDate() == null) {
                continue; // matériel pas encore remis : pas de retard
            }
            if (l.markLateIfDue(LocalDate.now())) {
                changed++;
                // LoanLate : Notification seule
                publishAfterCommit("LoanLate | Alerte : Le prêt " + l.getId()
                        + " pour l'offre " + l.getListingId()
                        + " est en retard. Il devait être rendu le " + l.getDueDate()
                        + ". Emprunteur : " + l.getBorrowerId());
            }
        }
        return changed;
    }

    @Transactional
    public int processDueReminders() {
        List<Reminder> due = reminders.findBySentFalseAndSendAtLessThanEqualAndLoan_StatusIn(
                LocalDateTime.now(), List.of(LoanStatus.ACTIVE, LoanStatus.LATE));
        int sent = 0;
        for (Reminder r : due) {
            Loan l = r.getLoan();
            if (l.getStartDate() == null) {
                continue; // pas de rappel avant la remise
            }
            r.markSent();
            sent++;
            // LoanDueSoon : Notification seule
            publishAfterCommit("LoanDueSoon | Rappel : Le prêt " + l.getId()
                    + " pour l'offre " + l.getListingId()
                    + " doit être rendu le " + l.getDueDate()
                    + ". Emprunteur : " + l.getBorrowerId());
        }
        return sent;
    }

    /** Notification seulement (LoanCreated, LoanLate, LoanDueSoon). */
    private void publishAfterCommit(String message) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                loanProducer.envoyerNotification(message);
            }
        });
    }

    /** Catalogue + Notification (LoanStarted, LoanReturned). */
    private void publishToCatalogueAndNotification(String message) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                loanProducer.envoyerNotification(message);
                loanProducer.envoyerCatalogue(message);
            }
        });
    }

    private void checkParticipant(Loan l, UUID userId) {
        if (!l.getBorrowerId().equals(userId) && !l.getLenderId().equals(userId)) {
            throw new ForbiddenException("Vous ne participez pas à ce prêt.");
        }
    }
}