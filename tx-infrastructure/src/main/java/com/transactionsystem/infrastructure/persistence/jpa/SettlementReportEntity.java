package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 日结对账结果 {@code settlement_reports}。
 */
@Entity
@Table(name = "settlement_reports")
public class SettlementReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 业务日期（结算区时区下的日历日）。 */
    @Column(nullable = false)
    private LocalDate businessDate;

    @Column(nullable = false)
    private Long merchantId;

    @Column(nullable = false, length = 8)
    private String currency;

    /** 同期订单金额汇总。 */
    @Column(nullable = false)
    private BigDecimal ordersTotal;

    /** 账本销售收入汇总。 */
    @Column(nullable = false)
    private BigDecimal ledgerTotal;

    /** ordersTotal − ledgerTotal。 */
    @Column(nullable = false)
    private BigDecimal delta;

    /** 是否与账本完全一致。 */
    @Column(nullable = false)
    private boolean matched;

    /** 报告生成时间（UTC）。 */
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected SettlementReportEntity() {
    }

    public SettlementReportEntity(LocalDate businessDate, Long merchantId, String currency, BigDecimal ordersTotal,
                                  BigDecimal ledgerTotal, BigDecimal delta, boolean matched) {
        this.businessDate = businessDate;
        this.merchantId = merchantId;
        this.currency = currency;
        this.ordersTotal = ordersTotal;
        this.ledgerTotal = ledgerTotal;
        this.delta = delta;
        this.matched = matched;
    }

    public void replaceMetrics(BigDecimal ordersTotal, BigDecimal ledgerTotal, BigDecimal delta, boolean matched) {
        this.ordersTotal = ordersTotal;
        this.ledgerTotal = ledgerTotal;
        this.delta = delta;
        this.matched = matched;
    }
}
