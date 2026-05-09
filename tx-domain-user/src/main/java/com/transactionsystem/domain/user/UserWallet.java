package com.transactionsystem.domain.user;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.DomainException;
import com.transactionsystem.domain.shared.Money;

/**
 * 用户预付钱包聚合根：充值入账与下单扣款，币种必须与钱包一致。
 */
public final class UserWallet {

    private final Long userId;
    private Money balance;
    /** 与持久化乐观锁列对齐的版本号。 */
    private final long version;

    public UserWallet(Long userId, Money balance, long version) {
        this.userId = userId;
        this.balance = balance;
        this.version = version;
    }

    public Long userId() {
        return userId;
    }

    public Money balance() {
        return balance;
    }

    public long version() {
        return version;
    }

    /** 充值。 */
    public void deposit(Money amount) {
        ensureCurrency(amount.currency());
        balance = balance.add(amount);
    }

    /** 扣款；余额不足时抛出 {@link InsufficientBalanceException}。 */
    public void debit(Money amount) {
        ensureCurrency(amount.currency());
        try {
            balance = balance.subtract(amount);
        } catch (IllegalArgumentException ex) {
            throw new InsufficientBalanceException("Insufficient balance for user " + userId);
        }
    }

    private void ensureCurrency(Currency c) {
        if (balance.currency() != c) {
            throw new IllegalArgumentException("Currency mismatch for wallet " + userId);
        }
    }

    /** 用户余额不足以支付时的领域异常。 */
    public static final class InsufficientBalanceException extends DomainException {
        public InsufficientBalanceException(String message) {
            super(message);
        }
    }
}
