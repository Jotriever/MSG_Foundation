package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * UC-08: registerCouple, UC-09: renewCoupleIncome
 */
public class Couple {

    private final String coupleId;
    private String coupleName;
    private String offlineScreeningId;
    private BigDecimal weeklyGrossIncome;
    private LocalDate incomeLastUpdatedDate;
    private final LocalDate registeredDate;

    public Couple(String coupleId, String coupleName, String offlineScreeningId,
                  BigDecimal weeklyGrossIncome) {
        this.coupleId = coupleId;
        this.coupleName = coupleName;
        this.offlineScreeningId = offlineScreeningId;
        this.weeklyGrossIncome = weeklyGrossIncome;
        this.registeredDate = LocalDate.now();
        this.incomeLastUpdatedDate = LocalDate.now();
    }

    /** UC-09: renewCoupleIncome */
    public void setWeeklyGrossIncome(BigDecimal newIncome) {
        this.weeklyGrossIncome = newIncome;
        this.incomeLastUpdatedDate = LocalDate.now();
    }

    public String getCoupleId() { return coupleId; }
    public String getCoupleName() { return coupleName; }
    public String getOfflineScreeningId() { return offlineScreeningId; }
    public BigDecimal getWeeklyGrossIncome() { return weeklyGrossIncome; }
    public LocalDate getIncomeLastUpdatedDate() { return incomeLastUpdatedDate; }
    public LocalDate getRegisteredDate() { return registeredDate; }
}
