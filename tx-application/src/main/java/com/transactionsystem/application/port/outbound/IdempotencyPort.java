package com.transactionsystem.application.port.outbound;

import java.util.Optional;

/**
 * 幂等键存储：按 scope + key 读写已执行结果的序列化 payload。
 */
public interface IdempotencyPort {

    Optional<String> findPayload(String scope, String key);

    void record(String scope, String key, String payload);}
