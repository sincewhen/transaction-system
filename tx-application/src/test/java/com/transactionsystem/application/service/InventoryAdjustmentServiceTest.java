package com.transactionsystem.application.service;

import com.transactionsystem.application.port.outbound.InventoryPort;
import com.transactionsystem.application.port.outbound.ProductCatalogPort;
import com.transactionsystem.domain.merchant.Inventory;
import com.transactionsystem.domain.merchant.ProductSku;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** {@link InventoryAdjustmentService} Mockito 单测。 */
@ExtendWith(MockitoExtension.class)
class InventoryAdjustmentServiceTest {

    @Mock
    private ProductCatalogPort productCatalogPort;
    @Mock
    private InventoryPort inventoryPort;

    private InventoryAdjustmentService service() {
        return new InventoryAdjustmentService(productCatalogPort, inventoryPort, "CNY");
    }

    @Test
    void newListing_requiresUnitPrice() {
        when(productCatalogPort.find(1L, "sku")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> service().adjustStock(1L, "sku", 5, null));
    }

    @Test
    void existingListing_increasesQuantity() {
        ProductSku sku = new ProductSku(1L, "sku", Money.of(new BigDecimal("3.00"), Currency.CNY));
        when(productCatalogPort.find(1L, "sku")).thenReturn(Optional.of(sku));
        Inventory inventory = new Inventory(1L, "sku", 4, 0);
        when(inventoryPort.find(1L, "sku")).thenReturn(Optional.of(inventory));

        long qty = service().adjustStock(1L, "sku", 2, null);

        assertEquals(6L, qty);
        verify(inventoryPort).save(any(Inventory.class));
    }

    @Test
    void mismatchedUnitPrice_rejected() {
        ProductSku sku = new ProductSku(1L, "sku", Money.of(new BigDecimal("3.00"), Currency.CNY));
        when(productCatalogPort.find(1L, "sku")).thenReturn(Optional.of(sku));

        assertThrows(IllegalArgumentException.class,
                () -> service().adjustStock(1L, "sku", 2, new BigDecimal("9.99")));
    }
}
