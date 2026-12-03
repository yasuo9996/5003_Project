package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meta")
public class MetaController {

    @GetMapping
    public ApiResponse<Map<String, List<String>>> enums() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        map.put("assetTypes", List.of("STOCK", "ETF", "FUND", "BOND", "CASH", "CRYPTO", "OTHER"));
        map.put("accountTypes", List.of("BROKER", "BANK", "CASH", "CRYPTO_WALLET"));
        map.put("transactionTypes", List.of("BUY", "SELL", "DIVIDEND", "INTEREST", "DEPOSIT", "WITHDRAW", "TRANSFER", "FEE"));
        map.put("currencies", List.of("HKD", "USD", "USDT"));
        return ApiResponse.ok(map);
    }
}
