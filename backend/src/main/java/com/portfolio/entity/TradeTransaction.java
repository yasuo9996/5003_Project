package com.portfolio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Transaction")
public class TradeTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @Column(nullable = false)
    private String type;

    @Column(name = "trade_date", nullable = false)
    private String tradeDate;

    private Double quantity;

    private Double price;

    private Double fee = 0.0;

    @Column(nullable = false)
    private Double amount;

    private String notes;

    @Column(name = "created_at")
    private String createdAt;
}
