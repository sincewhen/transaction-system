package com.transactionsystem.application.port.outbound;

import com.transactionsystem.domain.merchant.ProductSku;

import java.util.Optional;

/**
 * 商品报价与「报价 + 初始库存」原子创建。
 */
public interface ProductCatalogPort {

    Optional<ProductSku> find(Long merchantId, String sku);

    /** 新建 SKU 报价并同时增加库存（用于首次入库）。 */
    void createListingAndIncreaseStock(ProductSku sku, long stockDelta);
}
