package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.LedgerPort;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantRepository;
import com.transactionsystem.infrastructure.persistence.jpa.SalesOrderRepository;
import com.transactionsystem.infrastructure.persistence.jpa.WalletLedgerEntity;
import com.transactionsystem.infrastructure.persistence.jpa.WalletLedgerRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * {@link LedgerPort} 实现：基于 wallet_ledger、sales_orders、merchants 提供入账与汇总。
 */
@Component
public class LedgerGateway implements LedgerPort {

    /** party_kind 常量：用户。 */
    private static final String PARTY_USER = "USER";
    /** party_kind 常量：商户。 */
    private static final String PARTY_MERCHANT = "MERCHANT";
    /** entry_kind：充值。 */
    private static final String ENTRY_DEPOSIT = "DEPOSIT";
    /** entry_kind：订单支付（用户侧）。 */
    private static final String ENTRY_ORDER_PAYMENT = "ORDER_PAYMENT";
    /** entry_kind：订单销售收入（商户侧）。 */
    private static final String ENTRY_ORDER_REVENUE = "ORDER_REVENUE";

    private final WalletLedgerRepository walletLedgerRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final MerchantRepository merchantRepository;

    public LedgerGateway(WalletLedgerRepository walletLedgerRepository,
                         SalesOrderRepository salesOrderRepository,
                         MerchantRepository merchantRepository) {
        this.walletLedgerRepository = walletLedgerRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.merchantRepository = merchantRepository;
    }

    @Override
    public void appendUserDeposit(Long userId, BigDecimal amount, String currencyCode, Instant occurredAt) {
        walletLedgerRepository.save(new WalletLedgerEntity(
                PARTY_USER,
                userId,
                ENTRY_DEPOSIT,
                amount,
                currencyCode,
                null,
                occurredAt));
    }

    @Override
    public void appendOrderSettlement(Long userId, Long merchantId, BigDecimal userDebit, BigDecimal merchantCredit,
                                      String currencyCode, Long orderId, Instant occurredAt) {
        walletLedgerRepository.save(new WalletLedgerEntity(
                PARTY_USER,
                userId,
                ENTRY_ORDER_PAYMENT,
                userDebit.negate(),
                currencyCode,
                orderId,
                occurredAt));
        walletLedgerRepository.save(new WalletLedgerEntity(
                PARTY_MERCHANT,
                merchantId,
                ENTRY_ORDER_REVENUE,
                merchantCredit,
                currencyCode,
                orderId,
                occurredAt));
    }

    @Override
    public BigDecimal sumMerchantSalesBetween(Long merchantId, Instant fromInclusive, Instant toExclusive) {
        return walletLedgerRepository.sumMerchantOrderRevenueBetween(merchantId, fromInclusive, toExclusive);
    }

    @Override
    public BigDecimal sumOrderTotalsBetween(Long merchantId, Instant fromInclusive, Instant toExclusive) {
        return salesOrderRepository.sumTotalsBetween(merchantId, fromInclusive, toExclusive);
    }

    @Override
    public List<Long> listMerchantIds() {
        return merchantRepository.findAllIds();
    }
}
