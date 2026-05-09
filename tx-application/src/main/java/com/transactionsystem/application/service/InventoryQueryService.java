package com.transactionsystem.application.service;

import com.transactionsystem.application.port.outbound.InventoryLineView;
import com.transactionsystem.application.port.outbound.InventoryReadPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商户库存列表查询。
 */
@Service
public class InventoryQueryService {
    private final InventoryReadPort inventoryReadPort;

    public InventoryQueryService(InventoryReadPort inventoryReadPort) {
        this.inventoryReadPort = inventoryReadPort;
    }

    @Transactional(readOnly = true)
    public List<InventoryLineView> listMerchantInventory(Long merchantId) {
        return inventoryReadPort.listMerchantInventory(merchantId);
    }
}
