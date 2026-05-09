package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * 账本流水表 {@code wallet_ledger}。
 */
@Entity
@Table(name = "wallet_ledger")
public class WalletLedgerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** USER / MERCHANT。 */
    @Column(nullable = false, length = 16)
    private String partyKind;

    @Column(nullable = false)
    private Long partyId;

    /** DEPOSIT / ORDER_PAYMENT / ORDER_REVENUE。 */
    @Column(nullable = false, length = 32)
    private String entryKind;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, length = 8)
    private String currency;

    /** 关联订单 ID（可空，例如充值）。 */
    private Long referenceOrderId;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();
    protected WalletLedgerEntity() {
    }

    public WalletLedgerEntity(String partyKind, Long partyId, String entryKind, BigDecimal amount, String currency,
                              Long referenceOrderId, Instant createdAt) {
        this.partyKind = partyKind;
        this.partyId = partyId;
        this.entryKind = entryKind;
        this.amount = amount;
        this.currency = currency;
        this.referenceOrderId = referenceOrderId;
        this.createdAt = createdAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
