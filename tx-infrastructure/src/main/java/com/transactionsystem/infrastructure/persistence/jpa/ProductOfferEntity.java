package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * SKU 报价表 {@code product_offers}，复合主键见 {@link ProductSkuId}。
 */
@Entity
@Table(name = "product_offers")
public class ProductOfferEntity {

    @EmbeddedId
    private ProductSkuId id;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false, length = 8)
    private String currency;

    protected ProductOfferEntity() {
    }

    public ProductOfferEntity(ProductSkuId id, BigDecimal unitPrice, String currency) {
        this.id = id;
        this.unitPrice = unitPrice;
        this.currency = currency;
    }

    public ProductSkuId getId() {
        return id;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public String getCurrency() {
        return currency;
    }
}
