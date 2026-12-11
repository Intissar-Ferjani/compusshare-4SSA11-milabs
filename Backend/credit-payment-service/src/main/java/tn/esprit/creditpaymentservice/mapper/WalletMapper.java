package tn.esprit.creditpaymentservice.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.creditpaymentservice.dto.CreditTransactionResponse;
import tn.esprit.creditpaymentservice.dto.HoldResponse;
import tn.esprit.creditpaymentservice.dto.WalletResponse;
import tn.esprit.creditpaymentservice.entity.CreditTransaction;
import tn.esprit.creditpaymentservice.entity.Hold;
import tn.esprit.creditpaymentservice.entity.Wallet;

@Component
public class WalletMapper {

    public WalletResponse toResponse(Wallet w, int blockedCredits) {
        return new WalletResponse(
                w.getId(),
                w.getUserId(),
                w.getBalance(),
                blockedCredits,
                w.getCap()
        );
    }

    public HoldResponse toHoldResponse(Hold h) {
        return new HoldResponse(
                h.getId(),
                h.getExchangeId(),
                h.getWalletId(),
                h.getAmount(),
                h.getStatus()
        );
    }

    public CreditTransactionResponse toTransactionResponse(CreditTransaction t) {
        return new CreditTransactionResponse(
                t.getId(),
                t.getWalletId(),
                t.getAmount(),
                t.getType(),
                t.getExchangeId(),
                t.getCreatedAt()
        );
    }
}
