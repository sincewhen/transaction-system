package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

/**
 * 商户钱包 {@code merchant_wallets}。
 */
@Entity
@Table(name = "merchant_wallets")
public class MerchantWalletEntity {

    @Id
    private Long merchantId;

    @Column(nullable = false)
    private BigDecimal balance;

    @Column(nullable = false, length = 8)
    private String currency;

    /** 乐观锁版本。 */
    @Version
    private long version;

    protected MerchantWalletEntity() {
    }

    public MerchantWalletEntity(Long merchantId, BigDecimal balance, String currency) {
        this.merchantId = merchantId;
        this.balance = balance;
        this.currency = currency;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public long getVersion() {
        return version;
    }
}
