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
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.domain.user.UserWallet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 下单用例：扣库存、扣用户款、入商户款、落订单与账本；支持幂等。
 */
@Service
public class PlaceOrderService {

    /** 下单幂等 scope。 */
    public static final String IDEMPOTENCY_SCOPE = "PLACE_ORDER";
    private final ProductCatalogPort productCatalogPort;
    private final InventoryPort inventoryPort;
    private final UserWalletPort userWalletPort;
    private final MerchantWalletPort merchantWalletPort;
    private final SalesOrderPort salesOrderPort;
    private final LedgerPort ledgerPort;
    private final IdempotencyPort idempotencyPort;

    public PlaceOrderService(ProductCatalogPort productCatalogPort,
                             InventoryPort inventoryPort,
                             UserWalletPort userWalletPort,
                             MerchantWalletPort merchantWalletPort,
                             SalesOrderPort salesOrderPort,
                             LedgerPort ledgerPort,
                             IdempotencyPort idempotencyPort) {
        this.productCatalogPort = productCatalogPort;
        this.inventoryPort = inventoryPort;
        this.userWalletPort = userWalletPort;
        this.merchantWalletPort = merchantWalletPort;
        this.salesOrderPort = salesOrderPort;
        this.ledgerPort = ledgerPort;
        this.idempotencyPort = idempotencyPort;
    }

    /** 幂等键命中时预先返回缓存结果。 */
    public Optional<PlaceOrderResult> previewIdempotent(String key) {        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return idempotencyPort.findPayload(IDEMPOTENCY_SCOPE, key).map(PlaceOrderResult::fromPayload);
    }

    /** 单笔下单完整事务编排。 */
    @Transactional
    public PlaceOrderResult place(Long userId, Long merchantId, String sku, long quantity,
                                  Optional<String> idempotencyKey) {        if (idempotencyKey.isPresent()) {
            Optional<String> existing = idempotencyPort.findPayload(IDEMPOTENCY_SCOPE, idempotencyKey.get());
            if (existing.isPresent()) {
                return PlaceOrderResult.fromPayload(existing.get());
            }
        }

        ProductSku listing = productCatalogPort.find(merchantId, sku)
                .orElseThrow(() -> new NotFoundException("Unknown SKU " + sku + " for merchant " + merchantId));

        Inventory inventory = inventoryPort.find(merchantId, sku)
                .orElseThrow(() -> new NotFoundException("Inventory not found for SKU " + sku));

        Money lineTotal = listing.lineTotal(quantity);

        inventory.decrease(quantity);
        inventoryPort.save(inventory);

        UserWallet userWallet = userWalletPort.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("User wallet not found for user " + userId));
        userWallet.debit(lineTotal);
        userWalletPort.save(userWallet);

        MerchantWallet merchantWallet = merchantWalletPort.findByMerchantId(merchantId)
                .orElseThrow(() -> new NotFoundException("Merchant wallet not found for merchant " + merchantId));
        merchantWallet.credit(lineTotal);
        merchantWalletPort.save(merchantWallet);

        OrderLine orderLine = new OrderLine(sku, quantity, listing.unitPrice(), lineTotal);
        SalesOrder order = salesOrderPort.create(userId, merchantId, orderLine);

        ledgerPort.appendOrderSettlement(userId, merchantId,
                lineTotal.value(),
                lineTotal.value(),
                lineTotal.currency().name(),
                order.id(),
                order.placedAt());

        PlaceOrderResult result = new PlaceOrderResult(
                order.id(),
                order.total().value(),
                order.total().currency().name(),
                userId,
                merchantId,
                sku,
                quantity);

        idempotencyKey.ifPresent(key -> idempotencyPort.record(IDEMPOTENCY_SCOPE, key, PlaceOrderResult.toPayload(result)));
        return result;
    }
}
