package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.Mortgage;
import com.msg.foundation.domain.entity.WeeklyRepaymentRecord;
import com.msg.foundation.domain.repository.WeeklyRepaymentRecordRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UC-11: enterActualRepayment
 */
public class RepaymentService {

    private static final RepaymentService INSTANCE = new RepaymentService();
    private final WeeklyRepaymentRecordRepository recordRepo = WeeklyRepaymentRecordRepository.getInstance();
    private final MortgageService mortgageService = MortgageService.getInstance();

    private RepaymentService() {}

    public static RepaymentService getInstance() { return INSTANCE; }

    /** UC-11 enterActualRepayment */
    public WeeklyRepaymentRecord enterActualRepayment(String mortgageAccountNumber,
                                                       LocalDate weekStart,
                                                       BigDecimal actualAmount,
                                                       String recordedBy) {
        Mortgage m = mortgageService.selectMortgage(mortgageAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("모기지를 찾을 수 없습니다: " + mortgageAccountNumber));

        BigDecimal expected = m.calculateExpectedRepayment();
        String id = recordRepo.nextId();
        WeeklyRepaymentRecord record = new WeeklyRepaymentRecord(
                id, mortgageAccountNumber, weekStart, expected, actualAmount, recordedBy);
        return recordRepo.save(record);
    }

    /** UC-11 selectMortgage — 기대 상환액 화면 표시용 */
    public List<ExpectedRepaymentItem> getExpectedRepayments(LocalDate weekStart) {
        return mortgageService.findAllActive().stream()
                .map(m -> new ExpectedRepaymentItem(
                        m.getAccountNumber(),
                        m.getCoupleId(),
                        m.getCouple() != null ? m.getCouple().getCoupleName() : "",
                        m.calculateExpectedRepayment(),
                        m.calculateFullWeeklyPayment(),
                        m.calculateSubsidy()))
                .collect(Collectors.toList());
    }

    public List<WeeklyRepaymentRecord> findByWeekStart(LocalDate weekStart) {
        return recordRepo.findByWeekStart(weekStart);
    }

    public record ExpectedRepaymentItem(
            String accountNumber,
            String coupleId,
            String coupleName,
            BigDecimal expectedAmount,
            BigDecimal fullWeeklyPayment,
            BigDecimal msgSubsidy) {}
}
