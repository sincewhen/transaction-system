package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;

/** 账本流水仓储。 */
public interface WalletLedgerRepository extends JpaRepository<WalletLedgerEntity, Long> {

    /** 汇总商户在区间内的 ORDER_REVENUE 金额（半开区间）。 */
    @Query("""
            SELECT coalesce(sum(w.amount), 0)
            FROM WalletLedgerEntity w
            WHERE w.partyKind = 'MERCHANT'
              AND w.entryKind = 'ORDER_REVENUE'
              AND w.partyId = :merchantId
              AND w.createdAt >= :fromInclusive
              AND w.createdAt < :toExclusive
            """)
    BigDecimal sumMerchantOrderRevenueBetween(@Param("merchantId") Long merchantId,
                                              @Param("fromInclusive") Instant fromInclusive,
                                              @Param("toExclusive") Instant toExclusive);
}
