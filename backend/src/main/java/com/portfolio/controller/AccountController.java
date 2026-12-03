package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import com.portfolio.dto.AccountDto;
import com.portfolio.dto.AccountSummaryDto;
import com.portfolio.service.AccountService;
import com.portfolio.service.HoldingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final HoldingService holdingService;

    @GetMapping
    public ApiResponse<List<AccountDto>> list() {
        return ApiResponse.ok(accountService.list());
    }

    @GetMapping("/summaries")
    public ApiResponse<List<AccountSummaryDto>> summaries() {
        return ApiResponse.ok(holdingService.accountSummaries());
    }

    @GetMapping("/{id}")
    public ApiResponse<AccountDto> get(@PathVariable Long id) {
        return ApiResponse.ok(accountService.get(id));
    }

    @PostMapping
    public ApiResponse<AccountDto> create(@Valid @RequestBody AccountDto dto) {
        return ApiResponse.ok("created", accountService.create(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<AccountDto> update(@PathVariable Long id, @Valid @RequestBody AccountDto dto) {
        return ApiResponse.ok("updated", accountService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        accountService.delete(id);
        return ApiResponse.ok("deleted", null);
    }
}
