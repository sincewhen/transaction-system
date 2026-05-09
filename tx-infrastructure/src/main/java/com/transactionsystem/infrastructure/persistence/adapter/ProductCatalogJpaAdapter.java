package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.ProductCatalogPort;
import com.transactionsystem.domain.merchant.ProductSku;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.infrastructure.persistence.jpa.InventoryEntity;
import com.transactionsystem.infrastructure.persistence.jpa.InventoryRepository;
import com.transactionsystem.infrastructure.persistence.jpa.ProductOfferEntity;
import com.transactionsystem.infrastructure.persistence.jpa.ProductOfferRepository;
import com.transactionsystem.infrastructure.persistence.jpa.ProductSkuId;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * {@link ProductCatalogPort}：维护 product_offers 与 inventories。
 */
@Component
public class ProductCatalogJpaAdapter implements ProductCatalogPort {

    private final ProductOfferRepository productOfferRepository;
    private final InventoryRepository inventoryRepository;

    public ProductCatalogJpaAdapter(ProductOfferRepository productOfferRepository,
                                    InventoryRepository inventoryRepository) {
        this.productOfferRepository = productOfferRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public Optional<ProductSku> find(Long merchantId, String sku) {
        ProductSkuId id = new ProductSkuId(merchantId, sku);
        return productOfferRepository.findById(id).map(this::toDomain);
    }

    @Override
    public void createListingAndIncreaseStock(ProductSku sku, long stockDelta) {
        ProductSkuId id = new ProductSkuId(sku.merchantId(), sku.sku());
        ProductOfferEntity offer = new ProductOfferEntity(id, sku.unitPrice().value(), sku.unitPrice().currency().name());
        productOfferRepository.save(offer);
        inventoryRepository.save(new InventoryEntity(id, stockDelta));
    }

    private ProductSku toDomain(ProductOfferEntity entity) {
        ProductSkuId id = entity.getId();
        Currency currency = Currency.valueOf(entity.getCurrency());
        Money price = Money.of(entity.getUnitPrice(), currency);
        return new ProductSku(id.getMerchantId(), id.getSku(), price);
    }
}
