package com.transactionsystem.infrastructure.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 幂等记录表 {@code idempotency_records}。
 */
@Entity
@Table(name = "idempotency_records")
public class IdempotencyRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 业务作用域，如 DEPOSIT / PLACE_ORDER。 */
    @Column(nullable = false, length = 64)
    private String scope;

    @Column(nullable = false, length = 128)
    private String idempotencyKey;

    /** 序列化后的响应快照（文本）。 */
    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    protected IdempotencyRecordEntity() {
    }

    public IdempotencyRecordEntity(String scope, String idempotencyKey, String payload) {
        this.scope = scope;
        this.idempotencyKey = idempotencyKey;
        this.payload = payload;
    }

    public String getPayload() {
        return payload;
    }
}
