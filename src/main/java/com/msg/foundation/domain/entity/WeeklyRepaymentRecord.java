package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * UC-11: enterActualRepayment
 * 자금 집행 관리자가 매주 실제 수금 후 입력하는 레코드.
 */
public class WeeklyRepaymentRecord {

    private final String recordId;
    private final String mortgageAccountNumber;
    private final LocalDate weekStartDate;
    private final BigDecimal expectedAmount;  // m.calculateExpectedRepayment() 자동 대입
    private final BigDecimal actualAmount;    // 0(미납) · 부분 · 과납 모두 허용
    private final LocalDate recordedDate;
    private final String recordedBy;

    public WeeklyRepaymentRecord(String recordId, String mortgageAccountNumber,
                                  LocalDate weekStartDate, BigDecimal expectedAmount,
                                  BigDecimal actualAmount, String recordedBy) {
        this.recordId = recordId;
        this.mortgageAccountNumber = mortgageAccountNumber;
        this.weekStartDate = weekStartDate;
        this.expectedAmount = expectedAmount;
        this.actualAmount = actualAmount;
        this.recordedDate = LocalDate.now();
        this.recordedBy = recordedBy;
    }

    public String getRecordId() { return recordId; }
    public String getMortgageAccountNumber() { return mortgageAccountNumber; }
    public LocalDate getWeekStartDate() { return weekStartDate; }
    public BigDecimal getExpectedAmount() { return expectedAmount; }
    public BigDecimal getActualAmount() { return actualAmount; }
    public LocalDate getRecordedDate() { return recordedDate; }
    public String getRecordedBy() { return recordedBy; }
}
