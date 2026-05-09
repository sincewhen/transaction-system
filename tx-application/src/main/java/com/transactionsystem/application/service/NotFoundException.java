package com.transactionsystem.application.service;

import com.transactionsystem.domain.shared.DomainException;

/**
 * 资源未找到时在 API 层映射为 HTTP 404。
 */
public final class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(message);
    }
}
