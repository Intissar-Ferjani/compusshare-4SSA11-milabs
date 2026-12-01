package tn.esprit.creditpaymentservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.creditpaymentservice.dto.CreditTransactionResponse;
import tn.esprit.creditpaymentservice.dto.HoldCreateRequest;
import tn.esprit.creditpaymentservice.dto.HoldResponse;
import tn.esprit.creditpaymentservice.dto.WalletResponse;
import tn.esprit.creditpaymentservice.entity.*;
import tn.esprit.creditpaymentservice.exception.PaymentRequiredException;
import tn.esprit.creditpaymentservice.exception.ResourceNotFoundException;
import tn.esprit.creditpaymentservice.mapper.WalletMapper;
import tn.esprit.creditpaymentservice.repository.CreditTransactionRepository;
import tn.esprit.creditpaymentservice.repository.HoldRepository;
import tn.esprit.creditpaymentservice.repository.WalletRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final HoldRepository holdRepository;
    private final CreditTransactionRepository transactionRepository;
    private final WalletMapper mapper;

    @Transactional
    public WalletResponse createWelcomeWallet(UUID userId) {
        if (walletRepository.existsByUserId(userId)) {
            throw new IllegalStateException("Wallet already exists for user " + userId);
        }
        Wallet wallet = walletRepository.save(Wallet.builder()
                .userId(userId)
                .balance(Wallet.WELCOME_CREDITS)
                .cap(Wallet.STANDARD_CAP)
                .build());
        transactionRepository.save(CreditTransaction.builder()
                .walletId(wallet.getId())
                .amount(Wallet.WELCOME_CREDITS)
                .type(TransactionType.WELCOME)
                .build());
        return mapper.toResponse(wallet, 0);
    }

    /** Returns the user's wallet, creating a welcome wallet if none exists. */
    public WalletResponse getMyWallet(UUID userId) {
        Wallet wallet = walletRepository.findByUserId(userId).orElse(null);
        if (wallet == null) {
            return createWelcomeWallet(userId);
        }
        int blocked = holdRepository.sumAmountByWalletIdAndStatus(wallet.getId(), HoldStatus.HELD);
        return mapper.toResponse(wallet, blocked);
    }

    @Transactional
    public HoldResponse createHold(HoldCreateRequest dto) {
        if (holdRepository.existsByExchangeId(dto.exchangeId())) {
            throw new IllegalStateException("Hold already exists for exchange " + dto.exchangeId());
        }
        Wallet wallet = findWalletByUserId(dto.userId());
        if (wallet.getBalance() < dto.amount()) {
            throw new PaymentRequiredException("Insufficient credits: available=" + wallet.getBalance() + ", required=" + dto.amount());
        }
        wallet.debit(dto.amount());
        walletRepository.save(wallet);

        Hold hold = holdRepository.save(Hold.builder()
                .exchangeId(dto.exchangeId())
                .walletId(wallet.getId())
                .amount(dto.amount())
                .status(HoldStatus.HELD)
                .build());

        transactionRepository.save(CreditTransaction.builder()
                .walletId(wallet.getId())
                .amount(-dto.amount())
                .type(TransactionType.HOLD)
                .exchangeId(dto.exchangeId())
                .build());

        return mapper.toHoldResponse(hold);
    }

    @Transactional
    public HoldResponse transferHold(UUID exchangeId, UUID providerId) {
        Hold hold = holdRepository.findByExchangeId(exchangeId)
                .orElseThrow(() -> new ResourceNotFoundException("Hold not found for exchange " + exchangeId));
        hold.transfer();
        holdRepository.save(hold);

        Wallet providerWallet = findWalletByUserId(providerId);
        int added = providerWallet.creditWithCap(hold.getAmount());
        walletRepository.save(providerWallet);

        transactionRepository.save(CreditTransaction.builder()
                .walletId(providerWallet.getId())
                .amount(added)
                .type(TransactionType.EARN)
                .exchangeId(exchangeId)
                .build());

        return mapper.toHoldResponse(hold);
    }

    @Transactional
    public HoldResponse releaseHold(UUID exchangeId) {
        Hold hold = holdRepository.findByExchangeId(exchangeId)
                .orElseThrow(() -> new ResourceNotFoundException("Hold not found for exchange " + exchangeId));
        hold.release();
        holdRepository.save(hold);

        Wallet requesterWallet = walletRepository.findById(hold.getWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found: " + hold.getWalletId()));
        int refunded = requesterWallet.creditWithCap(hold.getAmount());
        walletRepository.save(requesterWallet);

        transactionRepository.save(CreditTransaction.builder()
                .walletId(requesterWallet.getId())
                .amount(refunded)
                .type(TransactionType.RELEASE)
                .exchangeId(exchangeId)
                .build());

        return mapper.toHoldResponse(hold);
    }

    @Transactional(readOnly = true)
    public List<CreditTransactionResponse> getMyTransactions(UUID userId, TransactionType type) {
        Wallet wallet = findWalletByUserId(userId);
        List<CreditTransaction> list = (type == null)
                ? transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId())
                : transactionRepository.findByWalletIdAndTypeOrderByCreatedAtDesc(wallet.getId(), type);
        return list.stream().map(mapper::toTransactionResponse).toList();
    }

    private Wallet findWalletByUserId(UUID userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user " + userId));
    }
}
