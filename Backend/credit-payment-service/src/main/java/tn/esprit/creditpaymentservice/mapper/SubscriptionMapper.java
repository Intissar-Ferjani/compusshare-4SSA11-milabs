package tn.esprit.creditpaymentservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.creditpaymentservice.dto.SubscriptionResponse;
import tn.esprit.creditpaymentservice.entity.Subscription;

@Component
public class SubscriptionMapper {

    public SubscriptionResponse toResponse(Subscription s) {
        return new SubscriptionResponse(
                s.getId(),
                s.getUserId(),
                s.getPlan(),
                s.getStartDate(),
                s.getEndDate(),
                s.getStatus()
        );
    }
}
