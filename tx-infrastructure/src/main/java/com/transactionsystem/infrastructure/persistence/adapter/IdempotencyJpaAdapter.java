package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.IdempotencyPort;
import com.transactionsystem.infrastructure.persistence.jpa.IdempotencyRecordEntity;
import com.transactionsystem.infrastructure.persistence.jpa.IdempotencyRecordRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * {@link IdempotencyPort}：idempotency_records 表读写。
 */
@Component
public class IdempotencyJpaAdapter implements IdempotencyPort {

    private final IdempotencyRecordRepository repository;

    public IdempotencyJpaAdapter(IdempotencyRecordRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findPayload(String scope, String key) {
        return repository.findByScopeAndIdempotencyKey(scope, key).map(IdempotencyRecordEntity::getPayload);
    }

    @Override
    @Transactional
    public void record(String scope, String key, String payload) {
        if (repository.findByScopeAndIdempotencyKey(scope, key).isPresent()) {
            return;
        }
        try {
            repository.saveAndFlush(new IdempotencyRecordEntity(scope, key, payload));
        } catch (DataIntegrityViolationException ex) {
            repository.findByScopeAndIdempotencyKey(scope, key)
                    .orElseThrow(() -> ex);
        }
    }
}
