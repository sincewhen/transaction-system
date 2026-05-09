package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.SalesOrderPort;
import com.transactionsystem.domain.order.OrderLine;
import com.transactionsystem.domain.order.SalesOrder;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.infrastructure.persistence.jpa.SalesOrderEntity;
import com.transactionsystem.infrastructure.persistence.jpa.SalesOrderLineEntity;
import com.transactionsystem.infrastructure.persistence.jpa.SalesOrderRepository;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * {@link SalesOrderPort}：订单与明细持久化。
 */
@Component
public class SalesOrderJpaAdapter implements SalesOrderPort {

    private final SalesOrderRepository salesOrderRepository;
    private final Clock clock;

    public SalesOrderJpaAdapter(SalesOrderRepository salesOrderRepository, Clock clock) {
        this.salesOrderRepository = salesOrderRepository;
        this.clock = clock;
    }

    @Override
    public SalesOrder create(Long userId, Long merchantId, OrderLine line) {
        Instant placedAt = Instant.now(clock);
        SalesOrderEntity order = new SalesOrderEntity(
                userId,
                merchantId,
                line.lineTotal().value(),
                line.lineTotal().currency().name(),
                placedAt);
        SalesOrderLineEntity lineEntity = new SalesOrderLineEntity(
                line.sku(),
                line.quantity(),
                line.unitPrice().value(),
                line.lineTotal().value());
        order.addLine(lineEntity);
        SalesOrderEntity saved = salesOrderRepository.save(order);
        return toDomain(saved);
    }

    @Override
    public Optional<SalesOrder> findById(Long orderId) {
        return salesOrderRepository.loadWithLines(orderId).map(this::toDomain);
    }

    private SalesOrder toDomain(SalesOrderEntity entity) {
        Currency currency = Currency.valueOf(entity.getCurrency());
        List<OrderLine> lines = entity.getLines().stream()
                .map(line -> new OrderLine(
                        line.getSku(),
                        line.getQuantity(),
                        Money.of(line.getUnitPrice(), currency),
                        Money.of(line.getLineTotal(), currency)))
                .toList();
        Money total = Money.of(entity.getTotalAmount(), currency);
        return new SalesOrder(entity.getId(), entity.getUserId(), entity.getMerchantId(), lines, total, entity.getPlacedAt());
    }
}
