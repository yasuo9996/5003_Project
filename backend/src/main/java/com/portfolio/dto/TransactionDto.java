package com.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransactionDto {
    private Long transactionId;

    @NotNull
    private Long accountId;
    private String accountName;

    private Long assetId;
    private String assetSymbol;
    private String assetName;

    @NotBlank
    private String type;

    @NotBlank
    private String tradeDate;

    private Double quantity;
    private Double price;
    private Double fee = 0.0;

    @NotNull
    private Double amount;

    private String notes;
    private String createdAt;
}
