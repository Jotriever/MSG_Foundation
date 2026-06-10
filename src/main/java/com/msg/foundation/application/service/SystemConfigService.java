package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.SystemConfig;

import java.math.BigDecimal;

/**
 * UC-07: changeDefaultInterestRate
 */
public class SystemConfigService {

    private static final SystemConfigService INSTANCE = new SystemConfigService();

    private SystemConfigService() {}

    public static SystemConfigService getInstance() { return INSTANCE; }

    public SystemConfig get() { return SystemConfig.getInstance(); }

    /** UC-07: 신규 발급 기본 연이자율 변경만 허용. 기발급 모기지 불변. */
    public SystemConfig changeDefaultInterestRate(BigDecimal newRate) {
        SystemConfig sc = SystemConfig.getInstance();
        sc.setDefaultInterestRate(newRate);
        return sc;
    }

    public SystemConfig changeInitialCapital(BigDecimal capital) {
        SystemConfig sc = SystemConfig.getInstance();
        sc.setInitialCapital(capital);
        return sc;
    }
}
