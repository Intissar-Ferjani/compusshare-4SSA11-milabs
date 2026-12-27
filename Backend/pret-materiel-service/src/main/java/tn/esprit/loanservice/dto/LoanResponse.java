package tn.esprit.loanservice.dto;

import tn.esprit.loanservice.entity.Loan;
import tn.esprit.loanservice.entity.LoanStatus;
import java.time.LocalDate;
import java.util.UUID;

public record LoanResponse(UUID id, UUID exchangeId, String listingId, UUID borrowerId, UUID lenderId,
                           LocalDate startDate, LocalDate dueDate, LocalDate returnedAt, LoanStatus status) {
    public static LoanResponse from(Loan l){return new LoanResponse(l.getId(),l.getExchangeId(),l.getListingId(),l.getBorrowerId(),l.getLenderId(),l.getStartDate(),l.getDueDate(),l.getReturnedAt(),l.getStatus());}
}
