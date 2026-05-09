package com.transactionsystem.application.port.outbound;

import com.transactionsystem.domain.user.UserWallet;

import java.util.Optional;

/**
 * 用户钱包读写端口。
 */
public interface UserWalletPort {

    Optional<UserWallet> findByUserId(Long userId);

    /** 持久化聚合（含乐观锁更新）。 */
    UserWallet save(UserWallet wallet);}
