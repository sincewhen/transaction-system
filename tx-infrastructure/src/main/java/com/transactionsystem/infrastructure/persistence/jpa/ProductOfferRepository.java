package com.transactionsystem.infrastructure.persistence.jpa;

import com.transactionsystem.application.port.outbound.InventoryLineView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** SKU 报价仓储，含库存联接查询见自定义 JPQL。 */
public interface ProductOfferRepository extends JpaRepository<ProductOfferEntity, ProductSkuId> {

    /** 商户维度 SKU + 库存联合视图（无库存行则数量为 0）。 */
    @Query("""
            SELECT new com.transactionsystem.application.port.outbound.InventoryLineView(
                o.id.sku,
                coalesce(i.quantity, 0),
                o.unitPrice,
                o.currency)
            FROM ProductOfferEntity o
            LEFT JOIN InventoryEntity i ON i.id = o.id
            WHERE o.id.merchantId = :merchantId
            ORDER BY o.id.sku
            """)
    List<InventoryLineView> listInventoryLines(@Param("merchantId") Long merchantId);
}
