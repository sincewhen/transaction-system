package com.transactionsystem.application.port.outbound;

import java.util.List;

/**
 * 商户维度库存对外列表查询（读模型）。
 */
public interface InventoryReadPort {

    List<InventoryLineView> listMerchantInventory(Long merchantId);}
