package tn.esprit.loanservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.loanservice.dto.CreateLoanRequest;
import tn.esprit.loanservice.dto.LoanResponse;
import tn.esprit.loanservice.entity.Loan;

import java.time.LocalDate;

@Component
public class LoanMapper {

    public Loan toEntity(CreateLoanRequest dto, LocalDate dueDate) {
        return new Loan(
                dto.exchangeId(),
                dto.listingId(),
                dto.borrowerId(),
                dto.lenderId(),
                dueDate
        );
    }

    public LoanResponse toResponse(Loan l) {
        return new LoanResponse(
                l.getId(),
                l.getExchangeId(),
                l.getListingId(),
                l.getBorrowerId(),
                l.getLenderId(),
                l.getStartDate(),
                l.getDueDate(),
                l.getReturnedAt(),
                l.getStatus()
        );
    }
}