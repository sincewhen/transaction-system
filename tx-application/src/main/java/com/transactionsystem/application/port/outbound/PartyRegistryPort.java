package com.transactionsystem.application.port.outbound;

/**
 * 用户 / 商户主体注册（持久化由适配器实现）。
 */
public interface PartyRegistryPort {

    /** 创建用户并初始化钱包，返回新用户 ID。 */
    Long createUser();

    /** 创建商户并初始化钱包，返回新商户 ID。 */
    Long createMerchant();}
