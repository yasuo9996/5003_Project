package com.portfolio.dto;

import lombok.Data;

import java.util.List;

@Data
public class DashboardDto {
    private Double totalMarketValue;
    private Double totalCost;
    private Double totalUnrealizedPnl;
    private Double totalPnlPercent;
    private Long assetCount;
    private Long accountCount;
    private Long transactionCount;
    private List<NamedValue> byAssetType;
    private List<NamedValue> byAccount;
    private List<NamedValue> byCurrency;
    private List<NamedValue> bySector;
    private List<HoldingViewDto> topHoldings;
    private List<HoldingViewDto> topGainers;
    private List<HoldingViewDto> topLosers;

    @Data
    public static class NamedValue {
        private String name;
        private Double value;
        private Double percent;

        public NamedValue() {
        }

        public NamedValue(String name, Double value, Double percent) {
            this.name = name;
            this.value = value;
            this.percent = percent;
        }
    }
}
