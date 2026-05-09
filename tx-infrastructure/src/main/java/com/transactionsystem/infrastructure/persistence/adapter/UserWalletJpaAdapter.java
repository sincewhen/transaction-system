package com.transactionsystem.infrastructure.persistence.adapter;

import com.transactionsystem.application.port.outbound.UserWalletPort;
import com.transactionsystem.domain.shared.Currency;
import com.transactionsystem.domain.shared.Money;
import com.transactionsystem.domain.user.UserWallet;
import com.transactionsystem.infrastructure.persistence.PersistenceSupport;
import com.transactionsystem.infrastructure.persistence.jpa.UserWalletEntity;
import com.transactionsystem.infrastructure.persistence.jpa.UserWalletRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * {@link UserWalletPort} 的 JPA 映射实现。
 */
@Component
public class UserWalletJpaAdapter implements UserWalletPort {

    private final UserWalletRepository userWalletRepository;

    public UserWalletJpaAdapter(UserWalletRepository userWalletRepository) {
        this.userWalletRepository = userWalletRepository;
    }

    @Override
    public Optional<UserWallet> findByUserId(Long userId) {
        return userWalletRepository.findById(userId).map(this::toDomain);
    }

    @Override
    public UserWallet save(UserWallet wallet) {
        UserWalletEntity entity = userWalletRepository.findById(wallet.userId())
                .orElseThrow(() -> new IllegalStateException("Missing wallet row for user " + wallet.userId()));
        entity.setBalance(wallet.balance().value());
        UserWalletEntity saved = PersistenceSupport.guardOptimisticLock(() -> userWalletRepository.saveAndFlush(entity));
        return toDomain(saved);
    }

    private UserWallet toDomain(UserWalletEntity entity) {
        Currency currency = Currency.valueOf(entity.getCurrency());
        Money balance = Money.of(entity.getBalance(), currency);
        return new UserWallet(entity.getUserId(), balance, entity.getVersion());
    }
}
