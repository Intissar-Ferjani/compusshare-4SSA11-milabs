package tn.esprit.creditpaymentservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.creditpaymentservice.dto.CreditTransactionResponse;
import tn.esprit.creditpaymentservice.dto.ExchangeDto;
import tn.esprit.creditpaymentservice.dto.HoldCreateRequest;
import tn.esprit.creditpaymentservice.dto.HoldResponse;
import tn.esprit.creditpaymentservice.dto.WalletResponse;
import tn.esprit.creditpaymentservice.entity.TransactionType;
import tn.esprit.creditpaymentservice.feignClient.ExchangeClient;
import tn.esprit.creditpaymentservice.service.WalletService;

import java.util.List;
import java.util.UUID;

/**
 * The caller is identified by the X-User-Id header.
 * Later, the API Gateway will fill it from the JWT.
 */
@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private static final String USER_HEADER = "X-User-Id";

    private final WalletService walletService;
    private final ExchangeClient exchangeClient;

    @GetMapping("/me")
    public WalletResponse getMyWallet(@RequestHeader(USER_HEADER) UUID userId) {
        return walletService.getMyWallet(userId);
    }

    @PostMapping("/holds")
    public ResponseEntity<HoldResponse> createHold(@Valid @RequestBody HoldCreateRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.createHold(dto));
    }

    @GetMapping("/me/transactions")
    public List<CreditTransactionResponse> getMyTransactions(
            @RequestHeader(USER_HEADER) UUID userId,
            @RequestParam(required = false) TransactionType type) {
        return walletService.getMyTransactions(userId, type);
    }

    /** Synchronous OpenFeign call to exchange-service (via Eureka name "exchange"). */
    @GetMapping("/exchanges/{exchangeId}")
    public ExchangeDto getExchange(@PathVariable UUID exchangeId,
                                   @RequestHeader(USER_HEADER) UUID userId) {
        return exchangeClient.findById(exchangeId, userId);
    }
}
