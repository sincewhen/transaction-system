package com.transactionsystem.useraccount.web;

import com.transactionsystem.application.dto.DepositResult;
import com.transactionsystem.application.dto.WalletBalanceView;
import com.transactionsystem.application.service.WalletDepositService;
import com.transactionsystem.foundation.web.dto.DepositRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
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
 * 用户钱包：余额查询与充值。
 */
@RestController
@RequestMapping("/api/v1/users/{userId}/wallet")
@Validated
public class UserWalletController {

    private final WalletDepositService walletDepositService;

    public UserWalletController(WalletDepositService walletDepositService) {
        this.walletDepositService = walletDepositService;
    }

    /** GET — 查询用户钱包余额。 */
    @GetMapping
    public WalletBalanceView balance(@Positive @PathVariable Long userId) {
        return walletDepositService.getUserWallet(userId);
    }

    /**
     * 充值；请求头 {@code Idempotency-Key} 可选，用于防重复入账。
     */
    @PostMapping("/deposits")
    public ResponseEntity<DepositResult> deposit(@Positive @PathVariable Long userId,
                                                 @Valid @RequestBody DepositRequest request,
                                                 @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        Optional<String> keyOpt = Optional.ofNullable(idempotencyKey).filter(key -> !key.isBlank());
        if (keyOpt.isPresent()) {
            Optional<DepositResult> cached = walletDepositService.previewIdempotent(keyOpt.get());
            if (cached.isPresent()) {
                return ResponseEntity.ok(cached.get());
            }
        }
        DepositResult result = walletDepositService.deposit(userId, request.amount(), keyOpt);
        return ResponseEntity.ok(result);
    }
}
