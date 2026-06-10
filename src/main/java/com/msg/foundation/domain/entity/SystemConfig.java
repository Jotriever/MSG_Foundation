package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 싱글톤. 고정값: incomeThresholdRatio=0.28, weeksPerYear=52, mortgageTermMonths=360
 * 변경 가능: defaultInterestRate (UC-07)
 */
public class SystemConfig {

    private static final SystemConfig INSTANCE = new SystemConfig();

    private final BigDecimal incomeThresholdRatio = new BigDecimal("0.28");
    private final int weeksPerYear = 52;
    private final int mortgageTermMonths = 360;
    private BigDecimal defaultInterestRate = new BigDecimal("0.075");
    private BigDecimal initialCapital = new BigDecimal("100000.00");
    private LocalDate lastUpdatedDate = LocalDate.now();

    private SystemConfig() {}

    public static SystemConfig getInstance() { return INSTANCE; }

    /** UC-07: changeDefaultInterestRate — 신규 발급 기본값만 변경, 기발급 모기지 불변 */
    public void setDefaultInterestRate(BigDecimal newRate) {
        this.defaultInterestRate = newRate;
        this.lastUpdatedDate = LocalDate.now();
    }

    public void setInitialCapital(BigDecimal capital) {
        this.initialCapital = capital;
        this.lastUpdatedDate = LocalDate.now();
    }

    public BigDecimal getIncomeThresholdRatio() { return incomeThresholdRatio; }
    public int getWeeksPerYear() { return weeksPerYear; }
    public int getMortgageTermMonths() { return mortgageTermMonths; }
    public BigDecimal getDefaultInterestRate() { return defaultInterestRate; }
    public BigDecimal getInitialCapital() { return initialCapital; }
    public LocalDate getLastUpdatedDate() { return lastUpdatedDate; }
}
