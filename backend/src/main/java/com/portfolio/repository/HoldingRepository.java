package com.portfolio.repository;

import com.portfolio.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface HoldingRepository extends JpaRepository<Holding, Long> {

    Optional<Holding> findByAccount_AccountIdAndAsset_AssetId(Long accountId, Long assetId);

    List<Holding> findByAccount_AccountId(Long accountId);

    boolean existsByAccount_AccountId(Long accountId);

    boolean existsByAsset_AssetId(Long assetId);

    @Query("""
            SELECT h FROM Holding h
            JOIN FETCH h.account
            JOIN FETCH h.asset
            WHERE h.quantity <> 0
            ORDER BY h.account.accountId, h.asset.symbol
            """)
    List<Holding> findAllNonZeroWithRelations();

    void deleteByQuantity(Double quantity);
}
