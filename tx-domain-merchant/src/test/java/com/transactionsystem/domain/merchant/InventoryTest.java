package com.transactionsystem.domain.merchant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** {@link Inventory} 库存扣减规则单测。 */
class InventoryTest {

    @Test
    void decrease_success() {
        Inventory inventory = new Inventory(2L, "SKU-1", 5, 0);
        inventory.decrease(3);
        assertEquals(2, inventory.quantity());
    }

    @Test
    void decrease_insufficient_throws() {
        Inventory inventory = new Inventory(2L, "SKU-1", 1, 0);
        assertThrows(Inventory.InsufficientStockException.class, () -> inventory.decrease(2));
    }
}
