package com.transactionsystem.application.service;

import com.transactionsystem.application.dto.SettlementDayReport;
import com.transactionsystem.application.port.outbound.LedgerPort;
import com.transactionsystem.application.port.outbound.SettlementAuditPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link SettlementRunService} 对账逻辑 Mockito 单测。 */
@ExtendWith(MockitoExtension.class)
class SettlementRunServiceTest {

    @Mock
    private LedgerPort ledgerPort;
    @Mock
    private SettlementAuditPort settlementAuditPort;

    private SettlementRunService service() {
        return new SettlementRunService(ledgerPort, settlementAuditPort, "UTC", "CNY");
    }

    @Test
    void reconciliationPersistsMatchedFlag() {
        LocalDate today = LocalDate.of(2025, 5, 10);
        when(ledgerPort.listMerchantIds()).thenReturn(List.of(42L));
        when(ledgerPort.sumOrderTotalsBetween(any(), any(Instant.class), any(Instant.class)))
                .thenReturn(new BigDecimal("120.00"));
        when(ledgerPort.sumMerchantSalesBetween(any(), any(Instant.class), any(Instant.class)))
                .thenReturn(new BigDecimal("120.00"));

        service().reconcilePreviousDay(today);

        ArgumentCaptor<SettlementDayReport> captor = ArgumentCaptor.forClass(SettlementDayReport.class);
        verify(settlementAuditPort).persist(captor.capture());
        SettlementDayReport report = captor.getValue();
        assertTrue(report.matched());
        assertEquals(LocalDate.of(2025, 5, 9), report.businessDay());
    }

    @Test
    void reconciliationDetectsMismatch() {
        LocalDate today = LocalDate.of(2025, 5, 10);
        when(ledgerPort.listMerchantIds()).thenReturn(List.of(7L));
        when(ledgerPort.sumOrderTotalsBetween(any(), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.TEN);
        when(ledgerPort.sumMerchantSalesBetween(any(), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.ZERO);

        service().reconcilePreviousDay(today);

        ArgumentCaptor<SettlementDayReport> captor = ArgumentCaptor.forClass(SettlementDayReport.class);
        verify(settlementAuditPort).persist(captor.capture());
        assertFalse(captor.getValue().matched());
    }
}
