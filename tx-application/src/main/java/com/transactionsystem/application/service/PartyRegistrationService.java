package com.transactionsystem.application.service;

import com.transactionsystem.application.port.outbound.PartyRegistryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 注册用户与商户，并委托基础设施初始化钱包等数据。
 */
@Service
public class PartyRegistrationService {
    private final PartyRegistryPort partyRegistryPort;

    public PartyRegistrationService(PartyRegistryPort partyRegistryPort) {
        this.partyRegistryPort = partyRegistryPort;
    }

    /** 注册用户及其钱包，返回用户 ID。 */
    @Transactional
    public Long registerUser() {
        return partyRegistryPort.createUser();
    }

    /** 注册商户及其钱包，返回商户 ID。 */
    @Transactional
    public Long registerMerchant() {
        return partyRegistryPort.createMerchant();
    }
}
