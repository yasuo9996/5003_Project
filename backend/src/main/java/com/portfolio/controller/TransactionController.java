package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import com.portfolio.dto.TransactionDto;
import com.portfolio.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ApiResponse<List<TransactionDto>> list(
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) Long assetId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate
    ) {
        return ApiResponse.ok(transactionService.list(accountId, assetId, type, startDate, endDate));
    }

    @GetMapping("/{id}")
    public ApiResponse<TransactionDto> get(@PathVariable Long id) {
        return ApiResponse.ok(transactionService.get(id));
    }

    @PostMapping
    public ApiResponse<TransactionDto> create(@Valid @RequestBody TransactionDto dto) {
        return ApiResponse.ok("created", transactionService.create(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<TransactionDto> update(@PathVariable Long id, @Valid @RequestBody TransactionDto dto) {
        return ApiResponse.ok("updated", transactionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ApiResponse.ok("deleted", null);
    }
}
