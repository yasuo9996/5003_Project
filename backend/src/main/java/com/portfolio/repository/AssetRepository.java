package com.portfolio.repository;

import com.portfolio.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findBySymbol(String symbol);
    boolean existsBySymbol(String symbol);
    List<Asset> findByAssetType(String assetType);
    List<Asset> findByNameContainingIgnoreCaseOrSymbolContainingIgnoreCase(String name, String symbol);
}
