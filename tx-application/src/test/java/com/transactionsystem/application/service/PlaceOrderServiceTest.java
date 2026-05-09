package com.transactionsystem.application.service;

import com.transactionsystem.application.dto.PlaceOrderResult;
import com.transactionsystem.application.port.outbound.IdempotencyPort;
import com.transactionsystem.application.port.outbound.InventoryPort;
import com.transactionsystem.application.port.outbound.LedgerPort;
import com.transactionsystem.application.port.outbound.MerchantWalletPort;
import com.transactionsystem.application.port.outbound.ProductCatalogPort;
import com.transactionsystem.application.port.outbound.SalesOrderPort;
import com.transactionsystem.application.port.outbound.UserWalletPort;
import com.transactionsystem.domain.merchant.Inventory;
import com.transactionsystem.domain.merchant.MerchantWallet;
import com.transactionsystem.domain.merchant.ProductSku;
import com.transactionsystem.domain.order.OrderLine;
import com.transactionsystem.domain.order.SalesOrder;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.domain.user.UserWallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link PlaceOrderService} Mockito 单测。 */
@ExtendWith(MockitoExtension.class)
class PlaceOrderServiceTest {

    @Mock
    private ProductCatalogPort productCatalogPort;
    @Mock
    private InventoryPort inventoryPort;
    @Mock
    private UserWalletPort userWalletPort;
    @Mock
    private MerchantWalletPort merchantWalletPort;
    @Mock
    private SalesOrderPort salesOrderPort;
    @Mock
    private LedgerPort ledgerPort;
    @Mock
    private IdempotencyPort idempotencyPort;

    @InjectMocks
    private PlaceOrderService placeOrderService;

    @Test
    void happyPath_chargesWalletCreditsMerchantCreatesOrderAndLedger() {
        Long userId = 7L;
        Long merchantId = 9L;
        String sku = "SKU-1";
        long quantity = 2;

        ProductSku listing = new ProductSku(merchantId, sku, Money.of(new BigDecimal("10.00"), Currency.CNY));
        when(productCatalogPort.find(merchantId, sku)).thenReturn(Optional.of(listing));

        Inventory inventory = new Inventory(merchantId, sku, 5, 0);
        when(inventoryPort.find(merchantId, sku)).thenReturn(Optional.of(inventory));

        UserWallet userWallet = new UserWallet(userId, Money.of(new BigDecimal("100.00"), Currency.CNY), 0);
        when(userWalletPort.findByUserId(userId)).thenReturn(Optional.of(userWallet));

        MerchantWallet merchantWallet = new MerchantWallet(merchantId, Money.zero(Currency.CNY), 0);
        when(merchantWalletPort.findByMerchantId(merchantId)).thenReturn(Optional.of(merchantWallet));

        Money total = Money.of(new BigDecimal("20.00"), Currency.CNY);
        OrderLine persistedLine = new OrderLine(sku, quantity, listing.unitPrice(), total);
        Instant placedAt = Instant.parse("2025-05-01T10:15:30Z");
        SalesOrder order = new SalesOrder(555L, userId, merchantId, List.of(persistedLine), total, placedAt);
        when(salesOrderPort.create(eq(userId), eq(merchantId), any(OrderLine.class))).thenReturn(order);

        PlaceOrderResult result = placeOrderService.place(userId, merchantId, sku, quantity, Optional.empty());

        assertEquals(555L, result.orderId());
        verify(ledgerPort).appendOrderSettlement(eq(userId), eq(merchantId),
                eq(total.value()), eq(total.value()), eq("CNY"), eq(555L), eq(placedAt));
    }

    @Test
    void insufficientStock_propagates() {
        Long merchantId = 9L;
        String sku = "SKU-1";
        ProductSku listing = new ProductSku(merchantId, sku, Money.of(BigDecimal.TEN, Currency.CNY));
        when(productCatalogPort.find(merchantId, sku)).thenReturn(Optional.of(listing));
        Inventory inventory = new Inventory(merchantId, sku, 1, 0);
        when(inventoryPort.find(merchantId, sku)).thenReturn(Optional.of(inventory));

        assertThrows(com.transactionsystem.domain.merchant.Inventory.InsufficientStockException.class,
                () -> placeOrderService.place(1L, merchantId, sku, 3L, Optional.empty()));
    }
}
