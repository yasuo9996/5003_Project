package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import com.portfolio.dto.PriceDto;
import com.portfolio.service.PriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    @GetMapping
    public ApiResponse<List<PriceDto>> list(@RequestParam(required = false) Long assetId) {
        return ApiResponse.ok(priceService.list(assetId));
    }

    @GetMapping("/{id}")
    public ApiResponse<PriceDto> get(@PathVariable Long id) {
        return ApiResponse.ok(priceService.get(id));
    }

    @PostMapping
    public ApiResponse<PriceDto> create(@Valid @RequestBody PriceDto dto) {
        return ApiResponse.ok("created", priceService.create(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<PriceDto> update(@PathVariable Long id, @Valid @RequestBody PriceDto dto) {
        return ApiResponse.ok("updated", priceService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        priceService.delete(id);
        return ApiResponse.ok("deleted", null);
    }
}
