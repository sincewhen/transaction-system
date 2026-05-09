package com.transactionsystem.application.service;

import com.transactionsystem.application.dto.DepositResult;
import com.transactionsystem.application.dto.WalletBalanceView;
import com.transactionsystem.application.port.outbound.IdempotencyPort;
import com.transactionsystem.application.port.outbound.LedgerPort;
import com.transactionsystem.application.port.outbound.UserWalletPort;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.domain.user.UserWallet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * 用户钱包充值用例：账本入账 + 可选幂等。
 */
@Service
public class WalletDepositService {

    /** 充值幂等记录的 scope 常量。 */
    public static final String IDEMPOTENCY_SCOPE = "DEPOSIT";
    private final UserWalletPort userWalletPort;
    private final LedgerPort ledgerPort;
    private final IdempotencyPort idempotencyPort;
    private final Currency defaultCurrency;
    private final Clock clock;

    public WalletDepositService(UserWalletPort userWalletPort,
                                LedgerPort ledgerPort,
                                IdempotencyPort idempotencyPort,
                                Clock clock,
                                @Value("${app.default-currency:CNY}") String currencyCode) {
        this.userWalletPort = userWalletPort;
        this.ledgerPort = ledgerPort;
        this.idempotencyPort = idempotencyPort;
        this.clock = clock;
        this.defaultCurrency = Currency.valueOf(currencyCode);
    }

    /** 事务开始前探测幂等键是否已有结果（用于 Controller 快速返回）。 */
    public Optional<DepositResult> previewIdempotent(String key) {        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return idempotencyPort.findPayload(IDEMPOTENCY_SCOPE, key).map(DepositResult::fromPayload);
    }

    /** 执行充值：更新钱包、写账本、可选记录幂等 payload。 */
    @Transactional
    public DepositResult deposit(Long userId, BigDecimal amount, Optional<String> idempotencyKey) {        if (idempotencyKey.isPresent()) {
            Optional<String> existing = idempotencyPort.findPayload(IDEMPOTENCY_SCOPE, idempotencyKey.get());
            if (existing.isPresent()) {
                return DepositResult.fromPayload(existing.get());
            }
        }

        Money money = Money.of(amount, defaultCurrency);
        UserWallet wallet = userWalletPort.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("User wallet not found for user " + userId));
        wallet.deposit(money);
        userWalletPort.save(wallet);

        ledgerPort.appendUserDeposit(userId, money.value(), defaultCurrency.name(), Instant.now(clock));

        DepositResult result = new DepositResult(userId, wallet.balance().value(), defaultCurrency.name());
        idempotencyKey.ifPresent(key -> idempotencyPort.record(IDEMPOTENCY_SCOPE, key, DepositResult.toPayload(result)));
        return result;
    }

    /** 查询用户钱包余额视图。 */
    @Transactional(readOnly = true)
    public WalletBalanceView getUserWallet(Long userId) {        UserWallet wallet = userWalletPort.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("User wallet not found for user " + userId));
        return new WalletBalanceView(userId, wallet.balance().value(), wallet.balance().currency().name());
    }
}
