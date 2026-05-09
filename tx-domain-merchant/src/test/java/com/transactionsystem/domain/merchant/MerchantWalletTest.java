package com.transactionsystem.domain.merchant;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** {@link MerchantWallet} 入账单测。 */
class MerchantWalletTest {

    @Test
    void credit_increasesBalance() {
        MerchantWallet wallet = new MerchantWallet(5L, Money.zero(Currency.CNY), 0);
        wallet.credit(Money.of(new BigDecimal("12.34"), Currency.CNY));
        assertEquals(0, wallet.balance().value().compareTo(new BigDecimal("12.34")));
    }
}
