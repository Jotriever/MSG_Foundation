package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * UC-13: enterInvestmentReturn / createInvestment, UC-05: listing
 */
public class Investment {

    private final String itemNumber;
    private String itemName;
    private BigDecimal estimatedAnnualReturn;
    private LocalDate lastUpdatedDate;

    public Investment(String itemNumber, String itemName, BigDecimal estimatedAnnualReturn) {
        this.itemNumber = itemNumber;
        this.itemName = itemName;
        this.estimatedAnnualReturn = estimatedAnnualReturn;
        this.lastUpdatedDate = LocalDate.now();
    }

    /** UC-13: setEstimatedAnnualReturn */
    public void setEstimatedAnnualReturn(BigDecimal newReturn) {
        this.estimatedAnnualReturn = newReturn;
        this.lastUpdatedDate = LocalDate.now();
    }

    public String getItemNumber() { return itemNumber; }
    public String getItemName() { return itemName; }
    public BigDecimal getEstimatedAnnualReturn() { return estimatedAnnualReturn; }
    public LocalDate getLastUpdatedDate() { return lastUpdatedDate; }
}
