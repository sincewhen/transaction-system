package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

/** 订单仓储：聚合金额区间汇总与按 ID 预抓取明细。 */
public interface SalesOrderRepository extends JpaRepository<SalesOrderEntity, Long> {

    /** 半开区间内商户订单 total_amount 之和。 */
    @Query("""
            SELECT coalesce(sum(o.totalAmount), 0)
            FROM SalesOrderEntity o
            WHERE o.merchantId = :merchantId
              AND o.placedAt >= :fromInclusive
              AND o.placedAt < :toExclusive
            """)
    BigDecimal sumTotalsBetween(@Param("merchantId") Long merchantId,
                                @Param("fromInclusive") Instant fromInclusive,
                                @Param("toExclusive") Instant toExclusive);

    /** 避免 N+1：加载订单及其所有明细行。 */
    @Query("SELECT DISTINCT o FROM SalesOrderEntity o JOIN FETCH o.lines WHERE o.id = :id")
    Optional<SalesOrderEntity> loadWithLines(@Param("id") Long id);
}
