package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

/** 结算报告仓储：按业务日与商户唯一查找。 */
public interface SettlementReportRepository extends JpaRepository<SettlementReportEntity, Long> {

    Optional<SettlementReportEntity> findByBusinessDateAndMerchantId(LocalDate businessDate, Long merchantId);
}
