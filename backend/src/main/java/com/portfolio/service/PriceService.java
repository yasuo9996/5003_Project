package com.portfolio.service;

import com.portfolio.dto.PriceDto;
import com.portfolio.entity.Asset;
import com.portfolio.entity.Price;
import com.portfolio.exception.BusinessException;
import com.portfolio.repository.PriceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PriceService {

    private final PriceRepository priceRepository;
    private final AssetService assetService;

    public List<PriceDto> list(Long assetId) {
        if (assetId != null) {
            return priceRepository.findByAsset_AssetIdOrderByPriceDateDesc(assetId)
                    .stream().map(this::toDto).toList();
        }
        return priceRepository.findLatestPrices().stream().map(this::toDto).toList();
    }

    public PriceDto get(Long id) {
        return toDto(find(id));
    }

    @Transactional
    public PriceDto create(PriceDto dto) {
        Asset asset = assetService.find(dto.getAssetId());
        priceRepository.findByAsset_AssetIdAndPriceDate(dto.getAssetId(), dto.getPriceDate())
                .ifPresent(existing -> {
                    throw new BusinessException("Price already exists for this asset and date");
                });
        Price price = new Price();
        price.setAsset(asset);
        price.setPriceDate(dto.getPriceDate());
        price.setClosePrice(dto.getClosePrice());
        return toDto(priceRepository.save(price));
    }

    @Transactional
    public PriceDto update(Long id, PriceDto dto) {
        Price price = find(id);
        Asset asset = assetService.find(dto.getAssetId());
        priceRepository.findByAsset_AssetIdAndPriceDate(dto.getAssetId(), dto.getPriceDate())
                .filter(existing -> !existing.getPriceId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException("Price already exists for this asset and date");
                });
        price.setAsset(asset);
        price.setPriceDate(dto.getPriceDate());
        price.setClosePrice(dto.getClosePrice());
        return toDto(priceRepository.save(price));
    }

    @Transactional
    public void delete(Long id) {
        priceRepository.delete(find(id));
    }

    private Price find(Long id) {
        return priceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Price not found: " + id));
    }

    public PriceDto toDto(Price price) {
        PriceDto dto = new PriceDto();
        dto.setPriceId(price.getPriceId());
        dto.setAssetId(price.getAsset().getAssetId());
        dto.setAssetSymbol(price.getAsset().getSymbol());
        dto.setAssetName(price.getAsset().getName());
        dto.setPriceDate(price.getPriceDate());
        dto.setClosePrice(price.getClosePrice());
        return dto;
    }
}
