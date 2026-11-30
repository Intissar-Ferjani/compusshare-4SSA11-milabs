package tn.esprit.loanservice.scheduler;

import org.slf4j.Logger;import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;import org.springframework.stereotype.Component;
import tn.esprit.loanservice.service.LoanService;

@Component
public class LoanScheduler {
 private static final Logger log=LoggerFactory.getLogger(LoanScheduler.class);private final LoanService service;
 public LoanScheduler(LoanService service){this.service=service;}
 @Scheduled(cron="${campusshare.loan.overdue-cron}") public void detectLateLoans(){int n=service.markLateLoans();if(n>0)log.info("{} prêt(s) passé(s) au statut LATE",n);}
 @Scheduled(fixedDelayString="${campusshare.loan.reminder-fixed-delay-ms}") public void processReminders(){int n=service.processDueReminders();if(n>0)log.info("{} rappel(s) arrivé(s) à échéance marqué(s) comme traité(s). Aucun canal de notification n'est configuré pour le moment.",n);}
}
