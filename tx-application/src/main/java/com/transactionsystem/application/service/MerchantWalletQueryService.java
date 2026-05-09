package com.transactionsystem.application.service;

import com.transactionsystem.application.dto.WalletBalanceView;
import com.transactionsystem.application.port.outbound.MerchantWalletPort;
import com.transactionsystem.domain.merchant.MerchantWallet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商户钱包余额查询。
 */
@Service
public class MerchantWalletQueryService {
    private final MerchantWalletPort merchantWalletPort;

    public MerchantWalletQueryService(MerchantWalletPort merchantWalletPort) {
        this.merchantWalletPort = merchantWalletPort;
    }

    @Transactional(readOnly = true)
    public WalletBalanceView getMerchantWallet(Long merchantId) {
        MerchantWallet wallet = merchantWalletPort.findByMerchantId(merchantId)
                .orElseThrow(() -> new NotFoundException("Merchant wallet not found for merchant " + merchantId));
        return new WalletBalanceView(merchantId, wallet.balance().value(), wallet.balance().currency().name());
    }
}
