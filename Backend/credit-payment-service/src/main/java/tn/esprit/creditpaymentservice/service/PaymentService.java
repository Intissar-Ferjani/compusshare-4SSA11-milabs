package tn.esprit.creditpaymentservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.creditpaymentservice.dto.PaymentCreateRequest;
import tn.esprit.creditpaymentservice.dto.PaymentResponse;
import tn.esprit.creditpaymentservice.dto.StripeWebhookRequest;
import tn.esprit.creditpaymentservice.entity.*;
import tn.esprit.creditpaymentservice.exception.BadRequestException;
import tn.esprit.creditpaymentservice.mapper.PaymentMapper;
import tn.esprit.creditpaymentservice.producer.PaymentProducer;
import tn.esprit.creditpaymentservice.repository.CreditTransactionRepository;
import tn.esprit.creditpaymentservice.repository.PaymentRepository;
import tn.esprit.creditpaymentservice.repository.WalletRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final BigDecimal COMMISSION_RATE = new BigDecimal("0.10");

    private final PaymentRepository paymentRepository;
    private final WalletRepository walletRepository;
    private final CreditTransactionRepository transactionRepository;
    private final PaymentMapper mapper;
    private final PaymentProducer paymentProducer;

    @Value("${stripe.webhook.secret:whsec_test_campusshare_secret}")
    private String webhookSecret;

    @Transactional
    public PaymentResponse createPayment(UUID userId, PaymentCreateRequest dto) {
        BigDecimal commission = (dto.purpose() == PaymentPurpose.MISSION)
                ? dto.amountTnd().multiply(COMMISSION_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        String stripeRef = "pi_test_" + UUID.randomUUID().toString().substring(0, 12);

        Payment payment = paymentRepository.save(Payment.builder()
                .userId(userId)
                .amountTnd(dto.amountTnd())
                .commissionTnd(commission)
                .purpose(dto.purpose())
                .stripeRef(stripeRef)
                .status(PaymentStatus.PENDING)
                .build());

        paymentProducer.envoyerNotification("Nouveau paiement cree : " + payment.getPurpose() + " (" + payment.getAmountTnd() + " TND)");

        return mapper.toResponse(payment);
    }

    @Transactional
    public PaymentResponse handleWebhook(String signature, StripeWebhookRequest dto) {
        if (signature == null || !signature.equals(webhookSecret)) {
            throw new BadRequestException("Invalid Stripe webhook signature");
        }

        Payment payment = paymentRepository.findByStripeRef(dto.stripeRef())
                .orElseThrow(() -> new BadRequestException("Unknown stripeRef: " + dto.stripeRef()));

        if ("payment_intent.succeeded".equals(dto.eventType())) {
            payment.setStatus(PaymentStatus.SUCCEEDED);
            if (payment.getPurpose() == PaymentPurpose.CREDIT_PACK) {
                int credits = payment.getAmountTnd().intValue();
                walletRepository.findByUserId(payment.getUserId()).ifPresent(wallet -> {
                    int added = wallet.creditWithCap(credits);
                    walletRepository.save(wallet);
                    transactionRepository.save(CreditTransaction.builder()
                            .walletId(wallet.getId())
                            .amount(added)
                            .type(TransactionType.PURCHASE)
                            .build());
                });
            }
        } else if ("payment_intent.payment_failed".equals(dto.eventType())) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            throw new BadRequestException("Unsupported Stripe eventType: " + dto.eventType());
        }

        return mapper.toResponse(paymentRepository.save(payment));
    }
}
