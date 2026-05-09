package com.transactionsystem.settlement;

import com.transactionsystem.application.service.SettlementRunService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 按配置的 Cron 触发「前一自然日」对账任务。
 */
@Component
public class SettlementScheduler {

    private static final Logger log = LoggerFactory.getLogger(SettlementScheduler.class);

    private final SettlementRunService settlementRunService;
    private final ZoneId settlementZone;

    public SettlementScheduler(SettlementRunService settlementRunService,
                               @Value("${settlement.zone:UTC}") String settlementZone) {
        this.settlementRunService = settlementRunService;
        this.settlementZone = ZoneId.of(settlementZone);
    }

    /** 调度入口：默认每日 settlement.zone 凌晨 2 点执行。 */
    @Scheduled(cron = "${settlement.cron:0 0 2 * * *}", zone = "${settlement.zone:UTC}")
    public void reconcilePriorDay() {
        LocalDate today = LocalDate.now(settlementZone);
        log.info("Starting settlement reconciliation for previous business day relative to {}", today);
        settlementRunService.reconcilePreviousDay(today);
        log.info("Settlement reconciliation finished");
    }
}
