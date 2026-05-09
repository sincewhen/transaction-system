package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单头表 {@code sales_orders}。
 */
@Entity
@Table(name = "sales_orders")
public class SalesOrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long merchantId;

    /** 订单总金额。 */
    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Column(nullable = false, length = 8)
    private String currency;

    /** 下单时间。 */
    @Column(nullable = false)
    private Instant placedAt;

    /** 订单明细（级联持久化）。 */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SalesOrderLineEntity> lines = new ArrayList<>();

    protected SalesOrderEntity() {
    }

    public SalesOrderEntity(Long userId, Long merchantId, BigDecimal totalAmount, String currency, Instant placedAt) {
        this.userId = userId;
        this.merchantId = merchantId;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.placedAt = placedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public List<SalesOrderLineEntity> getLines() {
        return lines;
    }

    public void addLine(SalesOrderLineEntity line) {
        lines.add(line);
        line.setOrder(this);
    }
}
