package tn.esprit.loanservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.loanservice.dto.CreateLoanRequest;
import tn.esprit.loanservice.dto.ConditionReportRequest;
import tn.esprit.loanservice.entity.*;
import tn.esprit.loanservice.exception.BadRequestException;
import tn.esprit.loanservice.exception.ForbiddenException;
import tn.esprit.loanservice.exception.ResourceNotFoundException;
import tn.esprit.loanservice.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class LoanService {
 private final LoanRepository loans; private final ReminderRepository reminders; private final ConditionReportRepository reports;
 private final int defaultDurationDays; private final int reminderDaysBeforeDue;
 public LoanService(LoanRepository loans,ReminderRepository reminders,ConditionReportRepository reports,
   @Value("${campusshare.loan.default-duration-days}") int defaultDurationDays,
   @Value("${campusshare.loan.reminder-days-before-due}") int reminderDaysBeforeDue){
  this.loans=loans;this.reminders=reminders;this.reports=reports;this.defaultDurationDays=defaultDurationDays;this.reminderDaysBeforeDue=reminderDaysBeforeDue;
 }
 @Transactional public Loan create(CreateLoanRequest request){
  if(request.borrowerId().equals(request.lenderId())) throw new BadRequestException("L'emprunteur et le prêteur doivent être deux utilisateurs différents.");
  if(loans.existsByExchangeId(request.exchangeId())) throw new IllegalStateException("Un prêt existe déjà pour cet échange.");
  LocalDate due=request.dueDate()==null?LocalDate.now().plusDays(defaultDurationDays):request.dueDate();
  if(!due.isAfter(LocalDate.now())) throw new BadRequestException("La date de retour doit être postérieure à aujourd'hui.");
  Loan loan=new Loan(request.exchangeId(),request.listingId(),request.borrowerId(),request.lenderId(),due);
  loan.addReminder(new Reminder(due.minusDays(reminderDaysBeforeDue).atTime(LocalTime.of(9,0))));
  return loans.save(loan);
 }
 @Transactional(readOnly=true) public Loan getForParticipant(UUID id,UUID userId){
  Loan l=loans.findById(id).orElseThrow(()->new ResourceNotFoundException("Prêt introuvable : "+id));
  checkParticipant(l,userId);return l;
 }
 @Transactional(readOnly=true) public List<Loan> myLoans(UUID userId,LoanStatus status){
  return loans.findMine(userId,status);
 }
 @Transactional public Loan handover(UUID id,UUID userId,tn.esprit.loanservice.dto.ConditionReportDetailsRequest details){
  Loan l=getForParticipant(id,userId);if(!l.getLenderId().equals(userId))throw new ForbiddenException("Seul le prêteur peut enregistrer la remise du matériel.");
  if(l.getStatus()!=LoanStatus.ACTIVE || l.getStartDate()!=null)throw new IllegalStateException("La remise du matériel a déjà été enregistrée.");
  l.setStartDate(LocalDate.now());
  if(details!=null) l.addReport(new ConditionReport(ReportPhase.BEFORE,details.notes(),details.photoUrl()));
  return loans.save(l);
 }
 @Transactional public Loan markReturned(UUID id,UUID userId,tn.esprit.loanservice.dto.ConditionReportDetailsRequest details){
  Loan l=getForParticipant(id,userId);if(!l.getBorrowerId().equals(userId))throw new ForbiddenException("Seul l'emprunteur peut confirmer le retour du matériel.");
  if(l.getStartDate()==null)throw new IllegalStateException("La remise du matériel doit être enregistrée avant son retour.");
  l.markReturned();
  if(details!=null) l.addReport(new ConditionReport(ReportPhase.AFTER,details.notes(),details.photoUrl()));
  return loans.save(l);
 }
 @Transactional public ConditionReport addReport(UUID id,UUID userId,ConditionReportRequest request){
  Loan l=getForParticipant(id,userId);
  if(l.getStatus()==LoanStatus.RETURNED && request.phase()!=ReportPhase.AFTER)throw new IllegalStateException("Après le retour, seul un rapport AFTER est autorisé.");
  if(request.phase()==ReportPhase.AFTER && l.getStatus()!=LoanStatus.RETURNED)throw new IllegalStateException("Le rapport AFTER ne peut être ajouté qu'après le retour du matériel.");
  if(request.phase()==ReportPhase.BEFORE && l.getStartDate()!=null)throw new IllegalStateException("Le rapport BEFORE doit être ajouté avant la remise du matériel.");
  ConditionReport r=new ConditionReport(request.phase(),request.notes(),request.photoUrl());l.addReport(r);loans.save(l);return r;
 }
 @Transactional(readOnly=true) public List<ConditionReport> getReports(UUID id,UUID userId){getForParticipant(id,userId);return reports.findByLoanIdOrderByCreatedAtAsc(id);}
 @Transactional public int markLateLoans(){
  List<Loan> due=loans.findByStatusAndDueDateBefore(LoanStatus.ACTIVE,LocalDate.now());int changed=0;
  for(Loan l:due)if(l.markLateIfDue(LocalDate.now())){changed++;}
  return changed;
 }
 @Transactional public int processDueReminders(){
  List<Reminder> due=reminders.findBySentFalseAndSendAtLessThanEqualAndLoan_StatusIn(LocalDateTime.now(),List.of(LoanStatus.ACTIVE,LoanStatus.LATE));
  for(Reminder r:due)r.markSent();return due.size();
 }
 private void checkParticipant(Loan l,UUID userId){if(!l.getBorrowerId().equals(userId)&&!l.getLenderId().equals(userId))throw new ForbiddenException("Vous ne participez pas à ce prêt.");}
}
