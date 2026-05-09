package com.transactionsystem.merchant.web;

import com.transactionsystem.application.dto.WalletBalanceView;
import com.transactionsystem.application.service.MerchantWalletQueryService;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户钱包余额查询。
 */
@RestController
@RequestMapping("/api/v1/merchants/{merchantId}/wallet")
@Validated
public class MerchantWalletController {

    private final MerchantWalletQueryService merchantWalletQueryService;

    public MerchantWalletController(MerchantWalletQueryService merchantWalletQueryService) {
        this.merchantWalletQueryService = merchantWalletQueryService;
    }

    /** GET — 查询商户钱包余额。 */
    @GetMapping
    public WalletBalanceView wallet(@Positive @PathVariable Long merchantId) {
        return merchantWalletQueryService.getMerchantWallet(merchantId);
    }
}
