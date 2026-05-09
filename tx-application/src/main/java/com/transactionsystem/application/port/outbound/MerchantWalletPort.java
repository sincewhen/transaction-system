package com.transactionsystem.application.port.outbound;

import com.transactionsystem.domain.merchant.MerchantWallet;

import java.util.Optional;

/**
 * 商户钱包读写端口。
 */
public interface MerchantWalletPort {

    Optional<MerchantWallet> findByMerchantId(Long merchantId);

    MerchantWallet save(MerchantWallet wallet);}
