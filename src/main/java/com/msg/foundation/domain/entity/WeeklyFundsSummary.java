package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-01 결과로 생성되는 주간 자금 집계 엔티티.
 * 사용가능_자금 = 전주잔여자금 + 투자수익 + 실제상환수입 − 운영비 − 보조금지출
 * UC-03에서 모기지 등록 시 availableFunds 차감 (deductAvailableFunds)
 */
public class WeeklyFundsSummary {

    private static final int SCALE = 2;
    private static final RoundingMode RM = RoundingMode.HALF_UP;

    private final LocalDate weekStartDate;
    private BigDecimal availableFunds;
    private final BigDecimal priorRemainingFunds;
    private final BigDecimal weeklyInvestmentReturn;
    private final BigDecimal weeklyOperatingExpense;
    private final BigDecimal weeklyRepaymentIncome;
    private final BigDecimal weeklySubsidyExpense;
    private final List<String> newMortgageIds = new ArrayList<>();

    private WeeklyFundsSummary(LocalDate weekStartDate, BigDecimal availableFunds,
                                BigDecimal priorRemainingFunds,
                                BigDecimal weeklyInvestmentReturn, BigDecimal weeklyOperatingExpense,
                                BigDecimal weeklyRepaymentIncome, BigDecimal weeklySubsidyExpense) {
        this.weekStartDate = weekStartDate;
        this.availableFunds = availableFunds;
        this.priorRemainingFunds = priorRemainingFunds;
        this.weeklyInvestmentReturn = weeklyInvestmentReturn;
        this.weeklyOperatingExpense = weeklyOperatingExpense;
        this.weeklyRepaymentIncome = weeklyRepaymentIncome;
        this.weeklySubsidyExpense = weeklySubsidyExpense;
    }

    /**
     * UC-01 기본 흐름: calculateAndCreate
     * priorRepayments  = 직전 주(weekStart.minusWeeks(1))의 WeeklyRepaymentRecord 목록
     * priorRemaining   = 직전 주 잔여 자금 (없으면 ZERO)
     */
    public static WeeklyFundsSummary calculateAndCreate(
            LocalDate weekStart,
            List<Investment> investments,
            OperatingExpense oe,
            List<Mortgage> activeMortgages,
            List<WeeklyRepaymentRecord> priorRepayments,
            BigDecimal priorRemaining) {

        // (1) 주간 투자수익 = Σ(연간 예상 수익) ÷ 52
        BigDecimal investReturn = investments.stream()
                .map(Investment::getEstimatedAnnualReturn)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(52), SCALE, RM);

        // (2) 주간 운영비 = 연간 예상 운영비 ÷ 52
        BigDecimal opEx = oe.getEstimatedAnnualExpense()
                .divide(BigDecimal.valueOf(52), SCALE, RM);

        // (3) 주간 상환수입 = Σ(직전 주 실제 상환액)
        BigDecimal repaymentIncome = priorRepayments.stream()
                .map(WeeklyRepaymentRecord::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(SCALE, RM);

        // (4) 주간 보조금 지출 = Σ max(0, 전액_주간_지불 − 부부_상한)
        BigDecimal subsidyExpense = activeMortgages.stream()
                .map(Mortgage::calculateSubsidy)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(SCALE, RM);

        BigDecimal prior = priorRemaining.setScale(SCALE, RM);

        // (5) 사용가능_자금 = 전주잔여 + (1) + (3) − (2) − (4)
        BigDecimal available = prior.add(investReturn).add(repaymentIncome)
                .subtract(opEx).subtract(subsidyExpense)
                .setScale(SCALE, RM);

        return new WeeklyFundsSummary(weekStart, available, prior, investReturn, opEx, repaymentIncome, subsidyExpense);
    }

    /**
     * UC-03: 모기지 등록 승인 시 사용가능 자금 차감
     */
    public void deductAvailableFunds(BigDecimal price, String mortgageAccountNumber) {
        this.availableFunds = this.availableFunds.subtract(price).setScale(SCALE, RM);
        this.newMortgageIds.add(mortgageAccountNumber);
    }

    public LocalDate getWeekStartDate() { return weekStartDate; }
    public BigDecimal getAvailableFunds() { return availableFunds; }
    public BigDecimal getPriorRemainingFunds() { return priorRemainingFunds; }
    public BigDecimal getWeeklyInvestmentReturn() { return weeklyInvestmentReturn; }
    public BigDecimal getWeeklyOperatingExpense() { return weeklyOperatingExpense; }
    public BigDecimal getWeeklyRepaymentIncome() { return weeklyRepaymentIncome; }
    public BigDecimal getWeeklySubsidyExpense() { return weeklySubsidyExpense; }
    public List<String> getNewMortgageIds() { return newMortgageIds; }
}
