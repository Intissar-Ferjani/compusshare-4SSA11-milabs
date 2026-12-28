package tn.esprit.creditpaymentservice.feignClient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import tn.esprit.creditpaymentservice.dto.ExchangeDto;

import java.util.UUID;

@FeignClient(name = "exchange")
public interface ExchangeClient {

    @GetMapping("/api/exchanges/{id}")
    ExchangeDto findById(@PathVariable("id") UUID id,
                         @RequestHeader("X-User-Id") UUID userId);
}
