package com.msg.foundation.domain.entity;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * UC-03: registerMortgage, UC-10: renewTaxAndInsurance, UC-06: listing
 * - couple 참조는 transient (Gson 직렬화 제외), coupleId는 JSON 포함
 * - weeklyPIPayment는 발급 시 1회 계산 후 고정
 */
public class Mortgage {

    private static final int SCALE = 2;
    private static final int CALC_SCALE = 10;
    private static final RoundingMode RM = RoundingMode.HALF_UP;

    private final String accountNumber;
    private final String coupleId;
    private transient Couple couple; // 소득 조회용, JSON 제외
    private final BigDecimal originalPurchasePrice;
    private final BigDecimal annualInterestRate;
    private final BigDecimal weeklyPIPayment; // 발급 시 고정
    private BigDecimal annualRealEstateTax;
    private BigDecimal annualHomeownerInsurance;
    private final LocalDate issueDate;
    private LocalDate taxLastUpdatedDate;
    private LocalDate insuranceLastUpdatedDate;
    private MortgageStatus status;

    public Mortgage(String accountNumber, Couple couple,
                    BigDecimal originalPurchasePrice, BigDecimal annualInterestRate,
                    BigDecimal annualRealEstateTax, BigDecimal annualHomeownerInsurance) {
        this.accountNumber = accountNumber;
        this.couple = couple;
        this.coupleId = couple.getCoupleId();
        this.originalPurchasePrice = originalPurchasePrice.setScale(SCALE, RM);
        this.annualInterestRate = annualInterestRate;
        this.annualRealEstateTax = annualRealEstateTax.setScale(SCALE, RM);
        this.annualHomeownerInsurance = annualHomeownerInsurance.setScale(SCALE, RM);
        this.issueDate = LocalDate.now();
        this.taxLastUpdatedDate = LocalDate.now();
        this.insuranceLastUpdatedDate = LocalDate.now();
        this.status = MortgageStatus.ACTIVE;
        this.weeklyPIPayment = computeWeeklyPI(originalPurchasePrice, annualInterestRate);
    }

    /**
     * 월_P&I = P × [r(1+r)^360] / [(1+r)^360 − 1]
     * 주간_P&I = 월_P&I × 12 ÷ 52
     */
    private static BigDecimal computeWeeklyPI(BigDecimal price, BigDecimal annualRate) {
        BigDecimal r = annualRate.divide(BigDecimal.valueOf(12), CALC_SCALE, RM);
        BigDecimal onePlusR = BigDecimal.ONE.add(r);
        // (1+r)^360
        BigDecimal onePlusRPow360 = onePlusR.pow(360, new MathContext(CALC_SCALE));
        // numerator = r * (1+r)^360
        BigDecimal numerator = r.multiply(onePlusRPow360).setScale(CALC_SCALE, RM);
        // denominator = (1+r)^360 - 1
        BigDecimal denominator = onePlusRPow360.subtract(BigDecimal.ONE).setScale(CALC_SCALE, RM);
        BigDecimal monthlyPI = price.multiply(numerator.divide(denominator, CALC_SCALE, RM));
        BigDecimal weeklyPI = monthlyPI.multiply(BigDecimal.valueOf(12))
                .divide(BigDecimal.valueOf(52), SCALE, RM);
        return weeklyPI;
    }

    /** 전액_주간_지불 = 주간_P&I + (연간_부동산세 + 연간_보험료) ÷ 52 */
    public BigDecimal calculateFullWeeklyPayment() {
        BigDecimal escrow = annualRealEstateTax.add(annualHomeownerInsurance)
                .divide(BigDecimal.valueOf(52), SCALE, RM);
        return weeklyPIPayment.add(escrow);
    }

    /** 부부_상한 = 주간_총소득 × 0.28 */
    public BigDecimal calculateCoupleCap() {
        return couple.getWeeklyGrossIncome()
                .multiply(SystemConfig.getInstance().getIncomeThresholdRatio())
                .setScale(SCALE, RM);
    }

    /** 기대_상환액 = min(전액_주간_지불, 부부_상한) */
    public BigDecimal calculateExpectedRepayment() {
        return calculateFullWeeklyPayment().min(calculateCoupleCap());
    }

    /** MSG_보조금 = max(0, 전액_주간_지불 − 부부_상한) */
    public BigDecimal calculateSubsidy() {
        BigDecimal diff = calculateFullWeeklyPayment().subtract(calculateCoupleCap());
        return diff.max(BigDecimal.ZERO).setScale(SCALE, RM);
    }

    /** UC-10: renewTaxAndInsurance */
    public void setAnnualRealEstateTax(BigDecimal newTax) {
        this.annualRealEstateTax = newTax.setScale(SCALE, RM);
        this.taxLastUpdatedDate = LocalDate.now();
    }

    public void setAnnualHomeownerInsurance(BigDecimal newInsurance) {
        this.annualHomeownerInsurance = newInsurance.setScale(SCALE, RM);
        this.insuranceLastUpdatedDate = LocalDate.now();
    }

    public void attachCouple(Couple couple) { this.couple = couple; }

    public String getAccountNumber() { return accountNumber; }
    public String getCoupleId() { return coupleId; }
    public Couple getCouple() { return couple; }
    public BigDecimal getOriginalPurchasePrice() { return originalPurchasePrice; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public BigDecimal getWeeklyPIPayment() { return weeklyPIPayment; }
    public BigDecimal getAnnualRealEstateTax() { return annualRealEstateTax; }
    public BigDecimal getAnnualHomeownerInsurance() { return annualHomeownerInsurance; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getTaxLastUpdatedDate() { return taxLastUpdatedDate; }
    public LocalDate getInsuranceLastUpdatedDate() { return insuranceLastUpdatedDate; }
    public MortgageStatus getStatus() { return status; }
}
