package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import com.portfolio.dto.DashboardDto;
import com.portfolio.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardDto> overview() {
        return ApiResponse.ok(dashboardService.overview());
    }
}
