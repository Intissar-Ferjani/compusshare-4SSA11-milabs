package tn.esprit.loanservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import tn.esprit.loanservice.client.dto.WalletDto;

import java.util.UUID;

@FeignClient(name = "CREDIT-PAYMENT")
public interface CreditClient {

    @GetMapping("/api/wallets/me")
    WalletDto findWallet(@RequestHeader("X-User-Id") UUID userId);
}
