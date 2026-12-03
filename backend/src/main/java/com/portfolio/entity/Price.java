package com.portfolio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Price", uniqueConstraints = @UniqueConstraint(columnNames = {"asset_id", "price_date"}))
public class Price {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "price_id")
    private Long priceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "price_date", nullable = false)
    private String priceDate;

    @Column(name = "close_price", nullable = false)
    private Double closePrice;
}
