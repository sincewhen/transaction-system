package com.transactionsystem.application.port.outbound;

import com.transactionsystem.application.dto.SettlementDayReport;

/**
 * 日结对账报告持久化。
 */
public interface SettlementAuditPort {

    void persist(SettlementDayReport report);}
