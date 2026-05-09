package com.transactionsystem.foundation.web;

import com.transactionsystem.application.service.NotFoundException;
import com.transactionsystem.domain.merchant.Inventory;
import com.transactionsystem.domain.shared.OptimisticLockConflictException;
import com.transactionsystem.domain.user.UserWallet;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局 REST 异常映射：统一 Problem Details 响应体。
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** 资源不存在 → 404。 */
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        detail.setTitle("Resource not found");
        return detail;
    }

    /** 乐观锁冲突 → 409。 */
    @ExceptionHandler(OptimisticLockConflictException.class)
    public ProblemDetail handleOptimisticLock(OptimisticLockConflictException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setTitle("Concurrency conflict");
        return detail;
    }

    /** 余额不足、库存不足等业务冲突 → 409。 */
    @ExceptionHandler({UserWallet.InsufficientBalanceException.class, Inventory.InsufficientStockException.class})
    public ProblemDetail handleBusinessConflict(RuntimeException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        detail.setTitle("Business rule violation");
        return detail;
    }

    /** 非法参数 → 400。 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        detail.setTitle("Bad request");
        return detail;
    }

    /** Bean 校验失败 → 400（附带首个字段错误）。 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        detail.setTitle("Invalid payload");
        FieldError first = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        if (first != null) {
            detail.setDetail(first.getField() + ": " + first.getDefaultMessage());
        }
        return detail;
    }
}
