package com.transactionsystem.application.service;

import com.transactionsystem.application.port.outbound.InventoryPort;
import com.transactionsystem.application.port.outbound.ProductCatalogPort;
import com.transactionsystem.domain.merchant.Inventory;
import com.transactionsystem.domain.merchant.ProductSku;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 商户库存调整：支持首次上架（创建报价 + 库存）或既有 SKU 增量入库。
 */
@Service
public class InventoryAdjustmentService {
    private final ProductCatalogPort productCatalogPort;
    private final InventoryPort inventoryPort;
    private final Currency defaultCurrency;

    public InventoryAdjustmentService(ProductCatalogPort productCatalogPort,
                                      InventoryPort inventoryPort,
                                      @Value("${app.default-currency:CNY}") String currencyCode) {
        this.productCatalogPort = productCatalogPort;
        this.inventoryPort = inventoryPort;
        this.defaultCurrency = Currency.valueOf(currencyCode);
    }

    /**
     * @param deltaQuantity 入库增量（须为正）
     * @param unitPriceIfNewListing 新建 SKU 时必填；已存在时可校验与现价一致
     * @return 调整后的在库数量
     */
    @Transactional
    public long adjustStock(Long merchantId, String sku, long deltaQuantity, BigDecimal unitPriceIfNewListing) {        if (deltaQuantity <= 0) {
            throw new IllegalArgumentException("deltaQuantity must be positive");
        }
        var existingSku = productCatalogPort.find(merchantId, sku);
        if (existingSku.isEmpty()) {
            if (unitPriceIfNewListing == null) {
                throw new IllegalArgumentException("unitPrice required when SKU listing does not exist");
            }
            Money price = Money.of(unitPriceIfNewListing, defaultCurrency);
            ProductSku listing = new ProductSku(merchantId, sku, price);
            productCatalogPort.createListingAndIncreaseStock(listing, deltaQuantity);
            return loadQty(merchantId, sku);
        }

        Money existingPrice = existingSku.get().unitPrice();
        if (unitPriceIfNewListing != null) {
            Money requested = Money.of(unitPriceIfNewListing, defaultCurrency);
            if (requested.value().compareTo(existingPrice.value()) != 0) {
                throw new IllegalArgumentException("unitPrice does not match existing listing");
            }
        }

        Inventory inv = inventoryPort.find(merchantId, sku)
                .orElseThrow(() -> new IllegalStateException("Inventory row missing for existing SKU " + sku));
        inv.increase(deltaQuantity);
        inventoryPort.save(inv);
        return inv.quantity();
    }

    private long loadQty(Long merchantId, String sku) {
        return inventoryPort.find(merchantId, sku).map(Inventory::quantity).orElse(0L);
    }
}
