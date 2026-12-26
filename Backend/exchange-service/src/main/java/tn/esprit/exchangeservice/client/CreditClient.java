package tn.esprit.exchangeservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tn.esprit.exchangeservice.client.dto.HoldCreateRequest;
import tn.esprit.exchangeservice.client.dto.HoldResponse;

@FeignClient(name = "credit-payment")
public interface CreditClient {

    @PostMapping("/api/wallets/holds")
    HoldResponse createHold(@RequestBody HoldCreateRequest request);
}
