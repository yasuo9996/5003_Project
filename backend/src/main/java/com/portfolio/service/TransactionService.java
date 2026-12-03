package com.portfolio.service;

import com.portfolio.dto.TransactionDto;
import com.portfolio.entity.Account;
import com.portfolio.entity.Asset;
import com.portfolio.entity.TradeTransaction;
import com.portfolio.exception.BusinessException;
import com.portfolio.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionService {

    private static final Set<String> TYPES =
            Set.of("BUY", "SELL", "DIVIDEND", "INTEREST", "DEPOSIT", "WITHDRAW", "TRANSFER", "FEE");
    private static final Set<String> NEED_ASSET = Set.of("BUY", "SELL", "DIVIDEND");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final AssetService assetService;
    private final HoldingService holdingService;

    public List<TransactionDto> list(Long accountId, Long assetId, String type, String startDate, String endDate) {
        return transactionRepository.search(accountId, assetId, emptyToNull(type), emptyToNull(startDate), emptyToNull(endDate))
                .stream()
                .map(this::toDto)
                .toList();
    }

    public TransactionDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public TransactionDto create(TransactionDto dto) {
        validate(dto);
        TradeTransaction tx = new TradeTransaction();
        apply(tx, dto);
        tx.setCreatedAt(LocalDateTime.now().format(FMT));
        TradeTransaction saved = transactionRepository.save(tx);
        holdingService.rebuildAll();
        return toDto(saved);
    }

    @Transactional
    public TransactionDto update(Long id, TransactionDto dto) {
        validate(dto);
        TradeTransaction tx = find(id);
        apply(tx, dto);
        TradeTransaction saved = transactionRepository.save(tx);
        holdingService.rebuildAll();
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        TradeTransaction tx = find(id);
        transactionRepository.delete(tx);
        holdingService.rebuildAll();
    }

    private void validate(TransactionDto dto) {
        if (dto.getType() == null || !TYPES.contains(dto.getType())) {
            throw new BusinessException("Invalid transaction type. Allowed: " + TYPES);
        }
        if (NEED_ASSET.contains(dto.getType()) && dto.getAssetId() == null) {
            throw new BusinessException("Asset is required for " + dto.getType() + " transactions");
        }
        if (NEED_ASSET.contains(dto.getType())) {
            if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
                throw new BusinessException("Quantity must be positive for " + dto.getType());
            }
            if (dto.getPrice() == null || dto.getPrice() < 0) {
                throw new BusinessException("Price is required for " + dto.getType());
            }
        }
    }

    private void apply(TradeTransaction tx, TransactionDto dto) {
        Account account = accountService.find(dto.getAccountId());
        tx.setAccount(account);
        tx.setAsset(dto.getAssetId() == null ? null : assetService.find(dto.getAssetId()));
        tx.setType(dto.getType());
        tx.setTradeDate(dto.getTradeDate());
        tx.setQuantity(dto.getQuantity());
        tx.setPrice(dto.getPrice());
        tx.setFee(dto.getFee() == null ? 0.0 : dto.getFee());
        tx.setAmount(dto.getAmount());
        tx.setNotes(dto.getNotes());
    }

    private TradeTransaction find(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Transaction not found: " + id));
    }

    private String emptyToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    public TransactionDto toDto(TradeTransaction tx) {
        TransactionDto dto = new TransactionDto();
        dto.setTransactionId(tx.getTransactionId());
        dto.setAccountId(tx.getAccount().getAccountId());
        dto.setAccountName(tx.getAccount().getName());
        Asset asset = tx.getAsset();
        if (asset != null) {
            dto.setAssetId(asset.getAssetId());
            dto.setAssetSymbol(asset.getSymbol());
            dto.setAssetName(asset.getName());
        }
        dto.setType(tx.getType());
        dto.setTradeDate(tx.getTradeDate());
        dto.setQuantity(tx.getQuantity());
        dto.setPrice(tx.getPrice());
        dto.setFee(tx.getFee());
        dto.setAmount(tx.getAmount());
        dto.setNotes(tx.getNotes());
        dto.setCreatedAt(tx.getCreatedAt());
        return dto;
    }
}
