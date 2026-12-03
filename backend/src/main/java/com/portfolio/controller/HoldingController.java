package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import com.portfolio.dto.HoldingViewDto;
import com.portfolio.service.HoldingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/holdings")
@RequiredArgsConstructor
public class HoldingController {

    private final HoldingService holdingService;

    @GetMapping
    public ApiResponse<List<HoldingViewDto>> list(@RequestParam(required = false) Long accountId) {
        return ApiResponse.ok(holdingService.currentHoldings(accountId));
    }

    @PostMapping("/rebuild")
    public ApiResponse<Map<String, Object>> rebuild() {
        holdingService.rebuildAll();
        return ApiResponse.ok("rebuilt", Map.of("count", holdingService.currentHoldings(null).size()));
    }
}
