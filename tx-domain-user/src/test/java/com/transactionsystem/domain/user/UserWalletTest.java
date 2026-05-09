package com.transactionsystem.domain.user;

import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** {@link UserWallet} 聚合根单测。 */
class UserWalletTest {

    @Test
    void deposit_increasesBalance() {
        UserWallet wallet = new UserWallet(1L, Money.zero(Currency.CNY), 0);
        wallet.deposit(Money.of(new BigDecimal("50"), Currency.CNY));
        assertEquals(0, wallet.balance().value().compareTo(new BigDecimal("50.00")));
    }

    @Test
    void debit_insufficient_throws() {
        UserWallet wallet = new UserWallet(1L, Money.of(BigDecimal.TEN, Currency.CNY), 0);
        assertThrows(UserWallet.InsufficientBalanceException.class,
                () -> wallet.debit(Money.of(new BigDecimal("11"), Currency.CNY)));
    }
}
