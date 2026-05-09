package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

/** 用户主档仓储。 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {
}
