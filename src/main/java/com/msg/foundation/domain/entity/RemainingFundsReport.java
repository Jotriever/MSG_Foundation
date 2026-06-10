package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * UC-02: requestRecordRemainingFunds
 * 주 종료(일요일 23:59) 시점에 잔여 자금을 기록한 보고서.
 * 투자 관리자가 조회 가능.
 */
public class RemainingFundsReport {

    private final LocalDate weekStartDate;
    private final BigDecimal remainingFunds;
    private final LocalDate reportGeneratedDate;

    public static RemainingFundsReport createReport(LocalDate weekStartDate, BigDecimal remainingFunds) {
        return new RemainingFundsReport(weekStartDate, remainingFunds, LocalDate.now());
    }

    private RemainingFundsReport(LocalDate weekStartDate, BigDecimal remainingFunds,
                                  LocalDate reportGeneratedDate) {
        this.weekStartDate = weekStartDate;
        this.remainingFunds = remainingFunds;
        this.reportGeneratedDate = reportGeneratedDate;
    }

    public LocalDate getWeekStartDate() { return weekStartDate; }
    public BigDecimal getRemainingFunds() { return remainingFunds; }
    public LocalDate getReportGeneratedDate() { return reportGeneratedDate; }
}
