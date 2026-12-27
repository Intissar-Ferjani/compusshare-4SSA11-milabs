package tn.esprit.loanservice.dto;

import tn.esprit.loanservice.client.dto.ListingDto;
import tn.esprit.loanservice.client.dto.UserDto;

/** Prêt enrichi avec les données de catalogue et de user-service. */
public record LoanDetailsResponse(LoanResponse loan, ListingDto listing, UserDto borrower, UserDto lender) {}
