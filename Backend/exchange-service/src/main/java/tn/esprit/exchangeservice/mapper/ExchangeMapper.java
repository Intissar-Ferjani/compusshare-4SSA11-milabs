package tn.esprit.exchangeservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.exchangeservice.dto.ExchangeCreateRequest;
import tn.esprit.exchangeservice.dto.ExchangeResponse;
import tn.esprit.exchangeservice.entity.Confirmation;
import tn.esprit.exchangeservice.entity.ExchangeRequest;
import tn.esprit.exchangeservice.entity.ExchangeStatus;

import java.util.UUID;

@Component
public class ExchangeMapper {

    public ExchangeRequest toEntity(ExchangeCreateRequest dto, UUID requesterId) {
        return ExchangeRequest.builder()
                .listingId(dto.listingId())
                .requesterId(requesterId)
                .providerId(dto.providerId())
                .type(dto.type())
                .urgent(dto.urgent())
                .status(ExchangeStatus.PENDING)
                .proposedSlot(dto.proposedSlot())
                .creditAmount(dto.creditAmount())
                .build();
    }

    public ExchangeResponse toResponse(ExchangeRequest e, Confirmation c) {
        return new ExchangeResponse(
                e.getId(),
                e.getListingId(),
                e.getRequesterId(),
                e.getProviderId(),
                e.getType(),
                e.isUrgent(),
                e.getStatus(),
                e.getProposedSlot(),
                e.getCreditAmount(),
                e.getCreatedAt(),
                c != null && c.isRequesterConfirmed(),
                c != null && c.isProviderConfirmed()
        );
    }
}
