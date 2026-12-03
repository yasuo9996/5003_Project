package com.portfolio.service;

import com.portfolio.dto.DashboardDto;
import com.portfolio.dto.HoldingViewDto;
import com.portfolio.repository.AccountRepository;
import com.portfolio.repository.AssetRepository;
import com.portfolio.repository.TransactionRepository;
import com.portfolio.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final HoldingService holdingService;
    private final AssetRepository assetRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public DashboardDto overview() {
        List<HoldingViewDto> holdings = holdingService.currentHoldings(null);
        double market = holdings.stream().mapToDouble(h -> MoneyUtil.nz(h.getMarketValue())).sum();
        double cost = holdings.stream().mapToDouble(h -> MoneyUtil.nz(h.getCostValue())).sum();
        double pnl = holdings.stream().mapToDouble(h -> MoneyUtil.nz(h.getUnrealizedPnl())).sum();

        DashboardDto dto = new DashboardDto();
        dto.setTotalMarketValue(MoneyUtil.round2(market));
        dto.setTotalCost(MoneyUtil.round2(cost));
        dto.setTotalUnrealizedPnl(MoneyUtil.round2(pnl));
        dto.setTotalPnlPercent(cost == 0 ? 0 : MoneyUtil.round2(pnl / cost * 100));
        dto.setAssetCount(assetRepository.count());
        dto.setAccountCount(accountRepository.count());
        dto.setTransactionCount(transactionRepository.count());
        dto.setByAssetType(group(holdings, HoldingViewDto::getAssetType, market));
        dto.setByAccount(group(holdings, HoldingViewDto::getAccountName, market));
        dto.setByCurrency(group(holdings, HoldingViewDto::getCurrency, market));
        dto.setBySector(groupBySector(holdings, market));
        dto.setTopHoldings(holdings.stream().limit(8).toList());
        dto.setTopGainers(holdings.stream()
                .sorted(Comparator.comparing(HoldingViewDto::getPnlPercent).reversed())
                .limit(5)
                .toList());
        dto.setTopLosers(holdings.stream()
                .sorted(Comparator.comparing(HoldingViewDto::getPnlPercent))
                .limit(5)
                .toList());
        return dto;
    }

    private List<DashboardDto.NamedValue> group(
            List<HoldingViewDto> holdings,
            java.util.function.Function<HoldingViewDto, String> keyFn,
            double total
    ) {
        Map<String, Double> map = holdings.stream().collect(Collectors.groupingBy(
                h -> fallback(keyFn.apply(h), "Other"),
                LinkedHashMap::new,
                Collectors.summingDouble(h -> MoneyUtil.nz(h.getMarketValue()))
        ));
        return map.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(e -> new DashboardDto.NamedValue(
                        e.getKey(),
                        MoneyUtil.round2(e.getValue()),
                        total == 0 ? 0 : MoneyUtil.round2(e.getValue() / total * 100)
                ))
                .toList();
    }

    private List<DashboardDto.NamedValue> groupBySector(List<HoldingViewDto> holdings, double total) {
        Map<Long, String> sectors = assetRepository.findAll().stream()
                .collect(Collectors.toMap(
                        a -> a.getAssetId(),
                        a -> fallback(a.getSector(), "Other"),
                        (a, b) -> a
                ));
        Map<String, Double> map = new LinkedHashMap<>();
        for (HoldingViewDto h : holdings) {
            String sector = sectors.getOrDefault(h.getAssetId(), "Other");
            map.merge(sector, MoneyUtil.nz(h.getMarketValue()), Double::sum);
        }
        return map.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(e -> new DashboardDto.NamedValue(
                        e.getKey(),
                        MoneyUtil.round2(e.getValue()),
                        total == 0 ? 0 : MoneyUtil.round2(e.getValue() / total * 100)
                ))
                .toList();
    }

    private String fallback(String value, String def) {
        return (value == null || value.isBlank()) ? def : value;
    }
}
