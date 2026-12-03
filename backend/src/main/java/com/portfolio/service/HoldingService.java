package com.portfolio.service;

import com.portfolio.dto.AccountSummaryDto;
import com.portfolio.dto.HoldingViewDto;
import com.portfolio.entity.Account;
import com.portfolio.entity.Asset;
import com.portfolio.entity.Holding;
import com.portfolio.entity.Price;
import com.portfolio.entity.TradeTransaction;
import com.portfolio.repository.AccountRepository;
import com.portfolio.repository.HoldingRepository;
import com.portfolio.repository.PriceRepository;
import com.portfolio.repository.TransactionRepository;
import com.portfolio.util.MoneyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HoldingService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<String> QTY_TYPES = Set.of("BUY", "SELL");

    private final HoldingRepository holdingRepository;
    private final TransactionRepository transactionRepository;
    private final PriceRepository priceRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public void rebuildAll() {
        holdingRepository.deleteAll();
        holdingRepository.flush();

        List<TradeTransaction> txs = transactionRepository.findAllByOrderByTradeDateAscTransactionIdAsc();
        Map<String, HoldingAcc> accMap = new HashMap<>();

        for (TradeTransaction tx : txs) {
            if (tx.getAsset() == null || !QTY_TYPES.contains(tx.getType())) {
                continue;
            }
            Long accountId = tx.getAccount().getAccountId();
            Long assetId = tx.getAsset().getAssetId();
            String key = accountId + ":" + assetId;
            HoldingAcc acc = accMap.computeIfAbsent(key, k -> new HoldingAcc(tx.getAccount(), tx.getAsset()));

            double qty = MoneyUtil.nz(tx.getQuantity());
            double price = MoneyUtil.nz(tx.getPrice());
            double fee = MoneyUtil.nz(tx.getFee());

            if ("BUY".equals(tx.getType())) {
                double costAdd = qty * price + fee;
                double newQty = acc.quantity + qty;
                if (newQty > 0) {
                    acc.avgCost = (acc.quantity * acc.avgCost + costAdd) / newQty;
                }
                acc.quantity = newQty;
            } else {
                acc.quantity = acc.quantity - qty;
                if (acc.quantity < 1e-10) {
                    acc.quantity = 0;
                    acc.avgCost = 0;
                }
            }
            acc.lastUpdated = tx.getTradeDate();
        }

        String now = LocalDateTime.now().format(FMT);
        List<Holding> toSave = new ArrayList<>();
        for (HoldingAcc acc : accMap.values()) {
            if (Math.abs(acc.quantity) < 1e-10) {
                continue;
            }
            Holding h = new Holding();
            h.setAccount(acc.account);
            h.setAsset(acc.asset);
            h.setQuantity(MoneyUtil.round4(acc.quantity));
            h.setAvgCost(MoneyUtil.round4(acc.avgCost));
            h.setLastUpdated(acc.lastUpdated != null ? acc.lastUpdated : now);
            toSave.add(h);
        }
        holdingRepository.saveAll(toSave);
    }

    public List<HoldingViewDto> currentHoldings(Long accountId) {
        List<Holding> holdings = holdingRepository.findAllNonZeroWithRelations();
        Map<Long, Double> latest = latestPriceMap();
        return holdings.stream()
                .filter(h -> accountId == null || h.getAccount().getAccountId().equals(accountId))
                .map(h -> toView(h, latest.get(h.getAsset().getAssetId())))
                .sorted(Comparator.comparing(HoldingViewDto::getMarketValue).reversed())
                .toList();
    }

    public List<AccountSummaryDto> accountSummaries() {
        List<HoldingViewDto> holdings = currentHoldings(null);
        Map<Long, AccountSummaryDto> map = new HashMap<>();
        for (Account account : accountRepository.findAll()) {
            AccountSummaryDto dto = new AccountSummaryDto();
            dto.setAccountId(account.getAccountId());
            dto.setName(account.getName());
            dto.setType(account.getType());
            dto.setCurrency(account.getCurrency());
            dto.setBroker(account.getBroker());
            dto.setMarketValue(0.0);
            dto.setCostValue(0.0);
            dto.setUnrealizedPnl(0.0);
            dto.setHoldingCount(0);
            dto.setHoldings(new ArrayList<>());
            map.put(account.getAccountId(), dto);
        }
        for (HoldingViewDto h : holdings) {
            AccountSummaryDto dto = map.get(h.getAccountId());
            if (dto == null) {
                continue;
            }
            dto.getHoldings().add(h);
            dto.setMarketValue(MoneyUtil.round2(dto.getMarketValue() + MoneyUtil.nz(h.getMarketValue())));
            dto.setCostValue(MoneyUtil.round2(dto.getCostValue() + MoneyUtil.nz(h.getCostValue())));
            dto.setUnrealizedPnl(MoneyUtil.round2(dto.getUnrealizedPnl() + MoneyUtil.nz(h.getUnrealizedPnl())));
            dto.setHoldingCount(dto.getHoldingCount() + 1);
        }
        return map.values().stream()
                .sorted(Comparator.comparing(AccountSummaryDto::getMarketValue).reversed())
                .toList();
    }

    private Map<Long, Double> latestPriceMap() {
        Map<Long, Double> map = new HashMap<>();
        for (Price p : priceRepository.findLatestPrices()) {
            map.put(p.getAsset().getAssetId(), p.getClosePrice());
        }
        return map;
    }

    public HoldingViewDto toView(Holding h, Double currentPrice) {
        Asset asset = h.getAsset();
        Account account = h.getAccount();
        double qty = MoneyUtil.nz(h.getQuantity());
        double avg = MoneyUtil.nz(h.getAvgCost());
        double price = currentPrice == null ? 0.0 : currentPrice;
        double cost = qty * avg;
        double market = qty * price;
        double pnl = market - cost;
        double pct = avg == 0 ? 0 : (price - avg) / avg * 100;

        HoldingViewDto dto = new HoldingViewDto();
        dto.setHoldingId(h.getHoldingId());
        dto.setAccountId(account.getAccountId());
        dto.setAccountName(account.getName());
        dto.setAssetId(asset.getAssetId());
        dto.setSymbol(asset.getSymbol());
        dto.setAssetName(asset.getName());
        dto.setAssetType(asset.getAssetType());
        dto.setCurrency(asset.getCurrency());
        dto.setQuantity(MoneyUtil.round4(qty));
        dto.setAvgCost(MoneyUtil.round4(avg));
        dto.setCurrentPrice(MoneyUtil.round4(price));
        dto.setCostValue(MoneyUtil.round2(cost));
        dto.setMarketValue(MoneyUtil.round2(market));
        dto.setUnrealizedPnl(MoneyUtil.round2(pnl));
        dto.setPnlPercent(MoneyUtil.round2(pct));
        dto.setLastUpdated(h.getLastUpdated());
        return dto;
    }

    private static class HoldingAcc {
        private final Account account;
        private final Asset asset;
        private double quantity;
        private double avgCost;
        private String lastUpdated;

        private HoldingAcc(Account account, Asset asset) {
            this.account = account;
            this.asset = asset;
        }
    }
}
