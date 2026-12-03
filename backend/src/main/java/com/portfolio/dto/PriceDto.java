package com.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PriceDto {
    private Long priceId;

    @NotNull
    private Long assetId;
    private String assetSymbol;
    private String assetName;

    @NotBlank
    private String priceDate;

    @NotNull
    private Double closePrice;
}
