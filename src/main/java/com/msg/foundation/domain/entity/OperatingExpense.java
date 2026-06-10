package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 싱글톤. UC-12: enterOperatingExpense
 */
public class OperatingExpense {

    private static final OperatingExpense INSTANCE = new OperatingExpense();

    private BigDecimal estimatedAnnualExpense = BigDecimal.ZERO;
    private LocalDate lastUpdatedDate = LocalDate.now();

    private OperatingExpense() {}

    public static OperatingExpense getInstance() { return INSTANCE; }

    /** UC-12: setEstimatedAnnualExpense */
    public void setEstimatedAnnualExpense(BigDecimal newValue) {
        this.estimatedAnnualExpense = newValue;
        this.lastUpdatedDate = LocalDate.now();
    }

    public BigDecimal getEstimatedAnnualExpense() { return estimatedAnnualExpense; }
    public LocalDate getLastUpdatedDate() { return lastUpdatedDate; }
}
