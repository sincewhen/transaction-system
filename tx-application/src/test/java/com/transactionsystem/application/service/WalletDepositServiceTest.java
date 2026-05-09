package com.transactionsystem.application.service;

import com.transactionsystem.application.port.outbound.IdempotencyPort;
import com.transactionsystem.application.port.outbound.LedgerPort;
import com.transactionsystem.application.port.outbound.UserWalletPort;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.domain.user.UserWallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link WalletDepositService} Mockito 单测。 */
@ExtendWith(MockitoExtension.class)
class WalletDepositServiceTest {

    @Mock
    private UserWalletPort userWalletPort;
    @Mock
    private LedgerPort ledgerPort;
    @Mock
    private IdempotencyPort idempotencyPort;

    private final Clock clock = Clock.fixed(Instant.parse("2025-01-02T03:04:05Z"), ZoneOffset.UTC);

    @Test
    void deposit_updatesBalanceAndAppendsLedger() {
        WalletDepositService service = new WalletDepositService(userWalletPort, ledgerPort, idempotencyPort, clock, "CNY");
        UserWallet wallet = new UserWallet(3L, Money.zero(Currency.CNY), 0);
        when(userWalletPort.findByUserId(3L)).thenReturn(Optional.of(wallet));

        service.deposit(3L, new BigDecimal("15.5"), Optional.empty());

        verify(userWalletPort).save(wallet);
        verify(ledgerPort).appendUserDeposit(eq(3L), eq(new BigDecimal("15.50")), eq("CNY"), eq(Instant.now(clock)));
        assertEquals(0, wallet.balance().value().compareTo(new BigDecimal("15.50")));
    }
}
