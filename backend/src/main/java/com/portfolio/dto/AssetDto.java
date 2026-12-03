package com.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssetDto {
    private Long assetId;

    @NotBlank
    private String symbol;

    @NotBlank
    private String name;

    @NotBlank
    private String assetType;

    private String currency = "HKD";
    private String exchange;
    private String sector;
    private String createdAt;
}
