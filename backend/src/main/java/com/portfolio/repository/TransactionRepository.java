package com.portfolio.repository;

import com.portfolio.entity.TradeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TradeTransaction, Long> {

    @Query("""
            SELECT t FROM TradeTransaction t
            LEFT JOIN FETCH t.account
            LEFT JOIN FETCH t.asset
            ORDER BY t.tradeDate ASC, t.transactionId ASC
            """)
    List<TradeTransaction> findAllByOrderByTradeDateAscTransactionIdAsc();

    @Query("""
            SELECT t FROM TradeTransaction t
            LEFT JOIN FETCH t.account a
            LEFT JOIN FETCH t.asset ast
            WHERE (:accountId IS NULL OR a.accountId = :accountId)
              AND (:assetId IS NULL OR ast.assetId = :assetId)
              AND (:type IS NULL OR t.type = :type)
              AND (:startDate IS NULL OR t.tradeDate >= :startDate)
              AND (:endDate IS NULL OR t.tradeDate <= :endDate)
            ORDER BY t.tradeDate DESC, t.transactionId DESC
            """)
    List<TradeTransaction> search(
            @Param("accountId") Long accountId,
            @Param("assetId") Long assetId,
            @Param("type") String type,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );

    boolean existsByAccount_AccountId(Long accountId);

    boolean existsByAsset_AssetId(Long assetId);

    List<TradeTransaction> findByAccount_AccountIdAndAsset_AssetIdOrderByTradeDateAscTransactionIdAsc(
            Long accountId, Long assetId);
}
