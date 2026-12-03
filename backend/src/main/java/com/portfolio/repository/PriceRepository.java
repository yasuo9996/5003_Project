package com.portfolio.repository;

import com.portfolio.entity.Price;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PriceRepository extends JpaRepository<Price, Long> {

    Optional<Price> findByAsset_AssetIdAndPriceDate(Long assetId, String priceDate);

    List<Price> findByAsset_AssetIdOrderByPriceDateDesc(Long assetId);

    boolean existsByAsset_AssetId(Long assetId);

    @Query("""
            SELECT p FROM Price p
            JOIN FETCH p.asset
            WHERE p.priceDate = (
                SELECT MAX(p2.priceDate) FROM Price p2 WHERE p2.asset.assetId = p.asset.assetId
            )
            """)
    List<Price> findLatestPrices();

    @Query("""
            SELECT p FROM Price p
            WHERE p.asset.assetId = :assetId
              AND p.priceDate = (
                  SELECT MAX(p2.priceDate) FROM Price p2 WHERE p2.asset.assetId = :assetId
              )
            """)
    Optional<Price> findLatestByAssetId(@Param("assetId") Long assetId);

    List<Price> findByPriceDateOrderByAsset_SymbolAsc(String priceDate);
}
