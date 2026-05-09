package com.transactionsystem.domain.merchant;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.DomainException;
import com.transactionsystem.domain.shared.Money;

/**
 * 商户结算钱包聚合：记录销售收入入账。
 */
public final class MerchantWallet {

    private final Long merchantId;
    private Money balance;
    /** 乐观锁版本号。 */
    private final long version;

    public MerchantWallet(Long merchantId, Money balance, long version) {
        this.merchantId = merchantId;
        this.balance = balance;
        this.version = version;
    }

    public Long merchantId() {
        return merchantId;
    }

    public Money balance() {
        return balance;
    }

    public long version() {
        return version;
    }

    /** 贷记入商户钱包（销售收入）。 */
    public void credit(Money amount) {
        ensureCurrency(amount.currency());
        balance = balance.add(amount);
    }

    private void ensureCurrency(Currency c) {
        if (balance.currency() != c) {
            throw new IllegalArgumentException("Currency mismatch for merchant wallet " + merchantId);
        }
    }

    /** 商户钱包未初始化等业务场景的异常（按需使用）。 */
    public static final class MerchantWalletNotFoundException extends DomainException {
        public MerchantWalletNotFoundException(String message) {
            super(message);
        }
    }
}
