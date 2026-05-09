package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.PartyRegistryPort;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantEntity;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantRepository;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantWalletEntity;
import com.transactionsystem.infrastructure.persistence.jpa.MerchantWalletRepository;
import com.transactionsystem.infrastructure.persistence.jpa.UserEntity;
import com.transactionsystem.infrastructure.persistence.jpa.UserRepository;
import com.transactionsystem.infrastructure.persistence.jpa.UserWalletEntity;
import com.transactionsystem.infrastructure.persistence.jpa.UserWalletRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * {@link PartyRegistryPort} 实现：创建用户/商户主档并初始化钱包账户。
 */
@Component
public class PartyRegistryJpaAdapter implements PartyRegistryPort {
    private final UserRepository userRepository;
    private final MerchantRepository merchantRepository;
    private final UserWalletRepository userWalletRepository;
    private final MerchantWalletRepository merchantWalletRepository;
    private final String defaultCurrency;

    public PartyRegistryJpaAdapter(UserRepository userRepository,
                                   MerchantRepository merchantRepository,
                                   UserWalletRepository userWalletRepository,
                                   MerchantWalletRepository merchantWalletRepository,
                                   @Value("${app.default-currency:CNY}") String defaultCurrency) {
        this.userRepository = userRepository;
        this.merchantRepository = merchantRepository;
        this.userWalletRepository = userWalletRepository;
        this.merchantWalletRepository = merchantWalletRepository;
        this.defaultCurrency = defaultCurrency;
    }

    @Override
    @Transactional
    public Long createUser() {
        UserEntity user = new UserEntity();
        UserEntity saved = userRepository.save(user);
        userWalletRepository.save(new UserWalletEntity(saved.getId(), BigDecimal.ZERO, defaultCurrency));
        return saved.getId();
    }

    @Override
    @Transactional
    public Long createMerchant() {
        MerchantEntity merchant = new MerchantEntity();
        MerchantEntity saved = merchantRepository.save(merchant);
        merchantWalletRepository.save(new MerchantWalletEntity(saved.getId(), BigDecimal.ZERO, defaultCurrency));
        return saved.getId();
    }
}
