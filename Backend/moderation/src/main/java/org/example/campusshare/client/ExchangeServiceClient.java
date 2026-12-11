package org.example.campusshare.client;

import org.example.campusshare.client.dto.ExchangeSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "exchange")
public interface ExchangeServiceClient {

    @GetMapping("/api/exchanges")
    List<ExchangeSummaryDto> getExchanges(@RequestParam(value = "status", required = false) String status);
}
