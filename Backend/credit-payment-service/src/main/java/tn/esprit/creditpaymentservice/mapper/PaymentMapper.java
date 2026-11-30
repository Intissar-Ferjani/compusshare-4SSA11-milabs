package tn.esprit.creditpaymentservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.creditpaymentservice.dto.PaymentResponse;
import tn.esprit.creditpaymentservice.entity.Payment;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getUserId(),
                p.getAmountTnd(),
                p.getCommissionTnd(),
                p.getPurpose(),
                p.getStripeRef(),
                p.getStatus()
        );
    }
}
