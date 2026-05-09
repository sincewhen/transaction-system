package com.transactionsystem.infrastructure.persistence;

import com.transactionsystem.domain.shared.OptimisticLockConflictException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.function.Supplier;

/**
 * 将 JPA/Hibernate 乐观锁异常转换为领域层 {@link OptimisticLockConflictException}。
 */
public final class PersistenceSupport {
    private PersistenceSupport() {
    }

    /** 包装 Repository 写操作，统一映射并发冲突。 */
    public static <T> T guardOptimisticLock(Supplier<T> supplier) {        try {
            return supplier.get();
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new OptimisticLockConflictException("Concurrent modification rejected");
        }
    }
}
