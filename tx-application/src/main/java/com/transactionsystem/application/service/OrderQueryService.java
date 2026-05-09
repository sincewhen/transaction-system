package com.transactionsystem.application.service;

import com.transactionsystem.application.port.outbound.SalesOrderPort;
import com.transactionsystem.domain.order.SalesOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订单查询。
 */
@Service
public class OrderQueryService {
    private final SalesOrderPort salesOrderPort;

    public OrderQueryService(SalesOrderPort salesOrderPort) {
        this.salesOrderPort = salesOrderPort;
    }

    /** 按 ID 加载订单聚合；不存在抛 {@link NotFoundException}。 */
    @Transactional(readOnly = true)
    public SalesOrder get(Long orderId) {
        return salesOrderPort.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }
}
