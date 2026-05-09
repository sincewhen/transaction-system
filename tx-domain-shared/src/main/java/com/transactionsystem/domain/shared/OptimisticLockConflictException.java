package com.transactionsystem.domain.shared;

/**
 * 表示并发更新冲突（通常对应数据库乐观锁 version 不匹配）。
 */
public final class OptimisticLockConflictException extends DomainException {

    public OptimisticLockConflictException(String message) {
        super(message);
    }
}
