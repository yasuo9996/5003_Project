package com.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AccountDto {
    private Long accountId;

    @NotBlank
    private String name;

    @NotBlank
    private String type;

    private String currency = "HKD";
    private String broker;
    private String createdAt;
}
