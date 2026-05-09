package com.transactionsystem.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/** Spring Data：{@link MerchantEntity}。 */
public interface MerchantRepository extends JpaRepository<MerchantEntity, Long> {

    /** 返回系统中全部商户 ID（用于日终遍历）。 */
    @Query("select m.id from MerchantEntity m")
    List<Long> findAllIds();
}
