package com.portfolio.dto;

import lombok.Data;

@Data
public class HoldingViewDto {
    private Long holdingId;
    private Long accountId;
    private String accountName;
    private Long assetId;
    private String symbol;
    private String assetName;
    private String assetType;
    private String currency;
    private Double quantity;
    private Double avgCost;
    private Double currentPrice;
    private Double costValue;
    private Double marketValue;
    private Double unrealizedPnl;
    private Double pnlPercent;
    private String lastUpdated;
}
