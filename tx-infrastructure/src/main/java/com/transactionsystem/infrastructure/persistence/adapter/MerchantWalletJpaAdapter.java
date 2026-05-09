package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.MerchantWalletPort;
import com.transactionsystem.domain.merchant.MerchantWallet;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.infrastructure.persistence.PersistenceSupport;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantWalletEntity;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantWalletRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * {@link MerchantWalletPort} 的 JPA 实现。
 */
@Component
public class MerchantWalletJpaAdapter implements MerchantWalletPort {

    private final MerchantWalletRepository merchantWalletRepository;

    public MerchantWalletJpaAdapter(MerchantWalletRepository merchantWalletRepository) {
        this.merchantWalletRepository = merchantWalletRepository;
    }

    @Override
    public Optional<MerchantWallet> findByMerchantId(Long merchantId) {
        return merchantWalletRepository.findById(merchantId).map(this::toDomain);
    }

    @Override
    public MerchantWallet save(MerchantWallet wallet) {
        MerchantWalletEntity entity = merchantWalletRepository.findById(wallet.merchantId())
                .orElseThrow(() -> new IllegalStateException("Missing wallet row for merchant " + wallet.merchantId()));
        entity.setBalance(wallet.balance().value());
        MerchantWalletEntity saved =
                PersistenceSupport.guardOptimisticLock(() -> merchantWalletRepository.saveAndFlush(entity));
        return toDomain(saved);
    }

    private MerchantWallet toDomain(MerchantWalletEntity entity) {
        Currency currency = Currency.valueOf(entity.getCurrency());
        Money balance = Money.of(entity.getBalance(), currency);
        return new MerchantWallet(entity.getMerchantId(), balance, entity.getVersion());
    }
}
