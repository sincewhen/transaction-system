package com.transactionsystem.application.service;

import com.transactionsystem.application.dto.SettlementDayReport;
import com.transactionsystem.application.port.outbound.LedgerPort;
import com.transactionsystem.application.port.outbound.SettlementAuditPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * 日终结算：按商户比对「订单总额」与「账本销售收入」，输出差异报告。
 */
@Service
public class SettlementRunService {
    private static final Logger log = LoggerFactory.getLogger(SettlementRunService.class);

    private final LedgerPort ledgerPort;
    private final SettlementAuditPort settlementAuditPort;
    private final ZoneId settlementZone;
    private final String defaultCurrency;

    public SettlementRunService(LedgerPort ledgerPort,
                                SettlementAuditPort settlementAuditPort,
                                @Value("${settlement.zone:UTC}") String zone,
                                @Value("${app.default-currency:CNY}") String defaultCurrency) {
        this.ledgerPort = ledgerPort;
        this.settlementAuditPort = settlementAuditPort;
        this.settlementZone = ZoneId.of(zone);
        this.defaultCurrency = defaultCurrency;
    }

    /**
     * 对 {@link #settlementZone} 内「今天的前一天」做闭开区间 [start, end) 汇总。
     *
     * @param todayInZone 结算时区下的当前日期（用于推导昨日）
     */
    @Transactional
    public void reconcilePreviousDay(LocalDate todayInZone) {        LocalDate targetDay = todayInZone.minusDays(1);
        ZonedDateTime start = targetDay.atStartOfDay(settlementZone);
        ZonedDateTime end = targetDay.plusDays(1).atStartOfDay(settlementZone);
        Instant from = start.toInstant();
        Instant to = end.toInstant();

        for (Long merchantId : ledgerPort.listMerchantIds()) {
            BigDecimal ordersTotal = ledgerPort.sumOrderTotalsBetween(merchantId, from, to);
            BigDecimal ledgerCredits = ledgerPort.sumMerchantSalesBetween(merchantId, from, to);
            BigDecimal delta = ordersTotal.subtract(ledgerCredits);
            boolean matched = delta.compareTo(BigDecimal.ZERO) == 0;
            SettlementDayReport report = new SettlementDayReport(
                    targetDay,
                    merchantId,
                    defaultCurrency,
                    matched,
                    ordersTotal,
                    ledgerCredits,
                    delta);
            settlementAuditPort.persist(report);
            if (!matched) {
                log.warn("Settlement mismatch merchant={} day={} ordersTotal={} ledgerCredits={} delta={}",
                        merchantId, targetDay, ordersTotal, ledgerCredits, delta);
            }
        }
    }
}
