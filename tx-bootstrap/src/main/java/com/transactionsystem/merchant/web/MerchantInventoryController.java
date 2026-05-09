package com.transactionsystem.merchant.web;

import com.transactionsystem.application.service.InventoryAdjustmentService;
import com.transactionsystem.application.service.InventoryQueryService;
import com.transactionsystem.foundation.web.dto.AdjustInventoryRequest;
import com.transactionsystem.foundation.web.dto.InventoryLineResponse;
import com.transactionsystem.foundation.web.dto.StockAdjustmentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商户库存：列表与入库调整。
 */
@RestController
@RequestMapping("/api/v1/merchants/{merchantId}/inventory")
@Validated
public class MerchantInventoryController {

    private final InventoryAdjustmentService inventoryAdjustmentService;
    private final InventoryQueryService inventoryQueryService;

    public MerchantInventoryController(InventoryAdjustmentService inventoryAdjustmentService,
                                       InventoryQueryService inventoryQueryService) {
        this.inventoryAdjustmentService = inventoryAdjustmentService;
        this.inventoryQueryService = inventoryQueryService;
    }

    /** GET — 列出商户 SKU 行（报价与库存）。 */
    @GetMapping
    public List<InventoryLineResponse> list(@Positive @PathVariable Long merchantId) {
        return inventoryQueryService.listMerchantInventory(merchantId).stream().map(InventoryLineResponse::fromView).toList();
    }

    /** POST — 入库增量调整（不存在 SKU 时需单价）。 */
    @PostMapping("/adjustments")
    public StockAdjustmentResponse adjust(@Positive @PathVariable Long merchantId,
                                          @Valid @RequestBody AdjustInventoryRequest request) {
        long quantityAfter = inventoryAdjustmentService.adjustStock(
                merchantId,
                request.sku(),
                request.deltaQuantity(),
                request.unitPrice());
        return new StockAdjustmentResponse(quantityAfter);
    }
}
