package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.InventoryReadPort;
import com.transactionsystem.application.port.outbound.InventoryLineView;
import com.transactionsystem.infrastructure.persistence.jpa.ProductOfferRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * {@link InventoryReadPort}：基于报价与库存联接查询商户在售 SKU 列表。
 */
@Component
public class InventoryReadJpaAdapter implements InventoryReadPort {

    private final ProductOfferRepository productOfferRepository;

    public InventoryReadJpaAdapter(ProductOfferRepository productOfferRepository) {
        this.productOfferRepository = productOfferRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryLineView> listMerchantInventory(Long merchantId) {
        return productOfferRepository.listInventoryLines(merchantId);
    }
}
