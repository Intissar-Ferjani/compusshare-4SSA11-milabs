package tn.esprit.loanservice.controller;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.loanservice.dto.*;
import tn.esprit.loanservice.entity.LoanStatus;
import tn.esprit.loanservice.service.LoanService;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
 private static final String USER_HEADER="X-User-Id"; private final LoanService service;
 public LoanController(LoanService service){this.service=service;}
 /** Endpoint technique pour initialiser un prêt. En intégration, il sera appelé par Exchange après acceptation d'un échange LOAN. */
 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public LoanResponse create(@RequestHeader(USER_HEADER) UUID userId,
                            @Valid @RequestBody CreateLoanRequest request) {
     return service.create(request, userId);
 }
 @GetMapping("/me") public List<LoanResponse> mine(@RequestHeader(USER_HEADER) UUID userId,@RequestParam(required=false) LoanStatus status){return service.myLoans(userId,status).stream().map(LoanResponse::from).toList();}
 @GetMapping("/{id}") public LoanResponse get(@PathVariable UUID id,@RequestHeader(USER_HEADER) UUID userId){return LoanResponse.from(service.getForParticipant(id,userId));}
 /** Prêt enrichi avec l'annonce (catalogue) et les deux comptes (user-service). */
 @GetMapping("/{id}/details") public LoanDetailsResponse details(@PathVariable UUID id,@RequestHeader(USER_HEADER) UUID userId){return service.getDetails(id,userId);}
 @PatchMapping("/{id}/handover") public LoanResponse handover(@PathVariable UUID id,@RequestHeader(USER_HEADER) UUID userId,@Valid @RequestBody(required=false) ConditionReportDetailsRequest details){return LoanResponse.from(service.handover(id,userId,details));}
 @PatchMapping("/{id}/return") public LoanResponse returned(@PathVariable UUID id,@RequestHeader(USER_HEADER) UUID userId,@Valid @RequestBody(required=false) ConditionReportDetailsRequest details){return LoanResponse.from(service.markReturned(id,userId,details));}
 @GetMapping("/{id}/reports") public List<ConditionReportResponse> reports(@PathVariable UUID id,@RequestHeader(USER_HEADER) UUID userId){return service.getReports(id,userId).stream().map(ConditionReportResponse::from).toList();}
    @PostMapping("/test-trigger-late")
    public String testLate() {
        int count = service.markLateLoans();
        return count + " alertes LoanLate envoyées à RabbitMQ.";
    }
}



