package com.transactionsystem.trading.web;

import com.transactionsystem.application.dto.PlaceOrderResult;
import com.transactionsystem.application.service.OrderQueryService;
import com.transactionsystem.application.service.PlaceOrderService;
import com.transactionsystem.foundation.web.dto.OrderDetailsResponse;
import com.transactionsystem.foundation.web.dto.PlaceOrderRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * 订单：创建（幂等可选）与详情查询。
 */
@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderController {

    private final PlaceOrderService placeOrderService;
    private final OrderQueryService orderQueryService;

    public OrderController(PlaceOrderService placeOrderService, OrderQueryService orderQueryService) {
        this.placeOrderService = placeOrderService;
        this.orderQueryService = orderQueryService;
    }

    /**
     * 创建订单；可选 {@code Idempotency-Key}，重复提交返回首次结果。
     */
    @PostMapping
    public ResponseEntity<PlaceOrderResult> place(@Valid @RequestBody PlaceOrderRequest request,
                                                  @RequestHeader(value = "Idempotency-Key", required = false)
                                                  String idempotencyKey) {
        Optional<String> keyOpt = Optional.ofNullable(idempotencyKey).filter(key -> !key.isBlank());
        if (keyOpt.isPresent()) {
            Optional<PlaceOrderResult> cached = placeOrderService.previewIdempotent(keyOpt.get());
            if (cached.isPresent()) {
                return ResponseEntity.ok(cached.get());
            }
        }
        PlaceOrderResult result = placeOrderService.place(
                request.userId(),
                request.merchantId(),
                request.sku(),
                request.quantity(),
                keyOpt);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /** 按 ID 查询订单及明细。 */
    @GetMapping("/{orderId}")
    public OrderDetailsResponse get(@Positive @PathVariable Long orderId) {
        return OrderDetailsResponse.fromDomain(orderQueryService.get(orderId));
    }
}
