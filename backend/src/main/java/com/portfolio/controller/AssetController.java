package com.portfolio.controller;

import com.portfolio.common.ApiResponse;
import com.portfolio.dto.AssetDto;
import com.portfolio.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @GetMapping
    public ApiResponse<List<AssetDto>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String assetType
    ) {
        return ApiResponse.ok(assetService.list(keyword, assetType));
    }

    @GetMapping("/{id}")
    public ApiResponse<AssetDto> get(@PathVariable Long id) {
        return ApiResponse.ok(assetService.get(id));
    }

    @PostMapping
    public ApiResponse<AssetDto> create(@Valid @RequestBody AssetDto dto) {
        return ApiResponse.ok("created", assetService.create(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<AssetDto> update(@PathVariable Long id, @Valid @RequestBody AssetDto dto) {
        return ApiResponse.ok("updated", assetService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        assetService.delete(id);
        return ApiResponse.ok("deleted", null);
    }
}
