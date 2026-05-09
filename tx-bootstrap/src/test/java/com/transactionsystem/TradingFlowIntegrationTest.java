package com.transactionsystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 集成测试：随机端口启动应用，内存 H2（MySQL 兼容模式）跑通注册→充值→入库→下单全流程。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("integration-test")
class TradingFlowIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    /** 覆盖注册、充值、上架库存与下单扣款的端到端场景。 */
    @Test
    void registerFundStockPurchase_flow() {
        Long userId = postCreatedId("/api/v1/users");
        Long merchantId = postCreatedId("/api/v1/merchants");

        HttpHeaders json = new HttpHeaders();
        json.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> deposit = restTemplate.postForEntity(
                "/api/v1/users/" + userId + "/wallet/deposits",
                new HttpEntity<>("{\"amount\":\"1000.00\"}", json),
                String.class);
        assertEquals(200, deposit.getStatusCode().value());

        ResponseEntity<String> stock = restTemplate.postForEntity(
                "/api/v1/merchants/" + merchantId + "/inventory/adjustments",
                new HttpEntity<>("{\"sku\":\"P1\",\"deltaQuantity\":10,\"unitPrice\":\"19.99\"}", json),
                String.class);
        assertEquals(200, stock.getStatusCode().value());

        String orderBody = """
                {"userId":%d,"merchantId":%d,"sku":"P1","quantity":2}
                """.formatted(userId, merchantId);
        ResponseEntity<String> order = restTemplate.postForEntity(
                "/api/v1/orders",
                new HttpEntity<>(orderBody, json),
                String.class);
        assertEquals(201, order.getStatusCode().value());

        ResponseEntity<Map> userWallet = restTemplate.getForEntity(
                "/api/v1/users/" + userId + "/wallet",
                Map.class);
        BigDecimal balance = new BigDecimal(userWallet.getBody().get("balance").toString());
        assertThat(balance).isEqualByComparingTo(new BigDecimal("960.02"));

        ResponseEntity<Map> merchantWallet = restTemplate.getForEntity(
                "/api/v1/merchants/" + merchantId + "/wallet",
                Map.class);
        BigDecimal merchantBal = new BigDecimal(merchantWallet.getBody().get("balance").toString());
        assertThat(merchantBal).isEqualByComparingTo(new BigDecimal("39.98"));
    }

    private Long postCreatedId(String path) {
        ResponseEntity<Map> response = restTemplate.postForEntity(path, HttpEntity.EMPTY, Map.class);
        assertEquals(201, response.getStatusCode().value());
        Object id = response.getBody().get("id");
        return id instanceof Number ? ((Number) id).longValue() : Long.parseLong(id.toString());
    }
}
