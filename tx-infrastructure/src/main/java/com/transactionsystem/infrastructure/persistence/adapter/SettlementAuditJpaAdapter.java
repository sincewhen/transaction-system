package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.dto.SettlementDayReport;
import com.transactionsystem.application.port.outbound.SettlementAuditPort;
import com.transactionsystem.infrastructure.persistence.jpa.SettlementReportEntity;
import com.transactionsystem.infrastructure.persistence.jpa.SettlementReportRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * {@link SettlementAuditPort}：写入 settlement_reports（支持按日更新同一商户指标）。
 */
@Component
public class SettlementAuditJpaAdapter implements SettlementAuditPort {

    private final SettlementReportRepository settlementReportRepository;

    public SettlementAuditJpaAdapter(SettlementReportRepository settlementReportRepository) {
        this.settlementReportRepository = settlementReportRepository;
    }

    @Override
    @Transactional
    public void persist(SettlementDayReport report) {
        settlementReportRepository.findByBusinessDateAndMerchantId(report.businessDay(), report.merchantId())
                .ifPresentOrElse(existing -> {
                    existing.replaceMetrics(
                            report.salesFromOrders(),
                            report.creditsFromLedger(),
                            report.delta(),
                            report.matched());
                    settlementReportRepository.save(existing);
                }, () -> settlementReportRepository.save(new SettlementReportEntity(
                        report.businessDay(),
                        report.merchantId(),
                        report.currency(),
                        report.salesFromOrders(),
                        report.creditsFromLedger(),
                        report.delta(),
                        report.matched())));
    }
}
