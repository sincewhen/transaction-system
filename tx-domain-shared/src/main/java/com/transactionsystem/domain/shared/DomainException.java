package com.transactionsystem.domain.shared;

/**
 * 领域层异常基类，承载明确的业务语义。
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
