package com.transactionsystem.application.port.outbound;

import com.transactionsystem.domain.order.OrderLine;
import com.transactionsystem.domain.order.SalesOrder;

import java.util.Optional;

/**
 * 销售订单持久化：创建与按 ID 加载。
 */
public interface SalesOrderPort {

    SalesOrder create(Long userId, Long merchantId, OrderLine line);

    Optional<SalesOrder> findById(Long orderId);}
