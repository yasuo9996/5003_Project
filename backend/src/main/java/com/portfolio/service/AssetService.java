package com.portfolio.service;

import com.portfolio.dto.AssetDto;
import com.portfolio.entity.Asset;
import com.portfolio.exception.BusinessException;
import com.portfolio.repository.AssetRepository;
import com.portfolio.repository.HoldingRepository;
import com.portfolio.repository.PriceRepository;
import com.portfolio.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AssetService {

    private static final Set<String> ASSET_TYPES =
            Set.of("STOCK", "ETF", "FUND", "BOND", "CASH", "CRYPTO", "OTHER");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AssetRepository assetRepository;
    private final TransactionRepository transactionRepository;
    private final HoldingRepository holdingRepository;
    private final PriceRepository priceRepository;

    public List<AssetDto> list(String keyword, String assetType) {
        List<Asset> assets;
        if (StringUtils.hasText(keyword)) {
            assets = assetRepository.findByNameContainingIgnoreCaseOrSymbolContainingIgnoreCase(keyword, keyword);
        } else if (StringUtils.hasText(assetType)) {
            assets = assetRepository.findByAssetType(assetType);
        } else {
            assets = assetRepository.findAll();
        }
        return assets.stream().map(this::toDto).toList();
    }

    public AssetDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public AssetDto create(AssetDto dto) {
        validateType(dto.getAssetType());
        if (assetRepository.existsBySymbol(dto.getSymbol())) {
            throw new BusinessException("Asset symbol already exists: " + dto.getSymbol());
        }
        Asset asset = new Asset();
        apply(asset, dto);
        asset.setCreatedAt(LocalDateTime.now().format(FMT));
        return toDto(assetRepository.save(asset));
    }

    @Transactional
    public AssetDto update(Long id, AssetDto dto) {
        validateType(dto.getAssetType());
        Asset asset = find(id);
        assetRepository.findBySymbol(dto.getSymbol())
                .filter(existing -> !existing.getAssetId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException("Asset symbol already exists: " + dto.getSymbol());
                });
        apply(asset, dto);
        return toDto(assetRepository.save(asset));
    }

    @Transactional
    public void delete(Long id) {
        Asset asset = find(id);
        if (transactionRepository.existsByAsset_AssetId(id)
                || holdingRepository.existsByAsset_AssetId(id)
                || priceRepository.existsByAsset_AssetId(id)) {
            throw new BusinessException("Cannot delete asset that is referenced by transactions, holdings or prices");
        }
        assetRepository.delete(asset);
    }

    public Asset find(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Asset not found: " + id));
    }

    private void validateType(String type) {
        if (type == null || !ASSET_TYPES.contains(type)) {
            throw new BusinessException("Invalid asset type. Allowed: " + ASSET_TYPES);
        }
    }

    private void apply(Asset asset, AssetDto dto) {
        asset.setSymbol(dto.getSymbol().trim());
        asset.setName(dto.getName().trim());
        asset.setAssetType(dto.getAssetType());
        asset.setCurrency(StringUtils.hasText(dto.getCurrency()) ? dto.getCurrency() : "HKD");
        asset.setExchange(dto.getExchange());
        asset.setSector(dto.getSector());
    }

    public AssetDto toDto(Asset asset) {
        AssetDto dto = new AssetDto();
        dto.setAssetId(asset.getAssetId());
        dto.setSymbol(asset.getSymbol());
        dto.setName(asset.getName());
        dto.setAssetType(asset.getAssetType());
        dto.setCurrency(asset.getCurrency());
        dto.setExchange(asset.getExchange());
        dto.setSector(asset.getSector());
        dto.setCreatedAt(asset.getCreatedAt());
        return dto;
    }
}
