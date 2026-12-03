package com.portfolio.dto;

import lombok.Data;

import java.util.List;

@Data
public class AccountSummaryDto {
    private Long accountId;
    private String name;
    private String type;
    private String currency;
    private String broker;
    private Double marketValue;
    private Double costValue;
    private Double unrealizedPnl;
    private Integer holdingCount;
    private List<HoldingViewDto> holdings;
}
