package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.*;
import com.msg.foundation.domain.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * UC-01: requestWeeklyFundsCalculation
 * UC-02: requestRecordRemainingFunds
 * UC-04: requestPrintWeeklyFundsReport
 */
public class WeeklyFundsService {

    private static final WeeklyFundsService INSTANCE = new WeeklyFundsService();

    private final InvestmentRepository investRepo = InvestmentRepository.getInstance();
    private final MortgageRepository mortgageRepo = MortgageRepository.getInstance();
    private final CoupleRepository coupleRepo = CoupleRepository.getInstance();
    private final WeeklyRepaymentRecordRepository recordRepo = WeeklyRepaymentRecordRepository.getInstance();
    private final WeeklyFundsSummaryRepository wfsRepo = WeeklyFundsSummaryRepository.getInstance();
    private final RemainingFundsReportRepository rfrRepo = RemainingFundsReportRepository.getInstance();

    private WeeklyFundsService() {}

    public static WeeklyFundsService getInstance() { return INSTANCE; }

    /** UC-01: 주간 사용가능 자금 계산 */
    public WeeklyFundsSummary requestWeeklyFundsCalculation(LocalDate weekStart) {
        List<Investment> investments = investRepo.findAll();
        OperatingExpense oe = OperatingExpense.getInstance();

        // 활성 모기지에 부부 객체 연결
        List<Mortgage> activeMortgages = mortgageRepo.findAllActive();
        activeMortgages.forEach(m -> {
            if (m.getCouple() == null) {
                coupleRepo.findById(m.getCoupleId()).ifPresent(m::attachCouple);
            }
        });

        // 직전 주 실제 상환 기록
        LocalDate previousWeekStart = weekStart.minusWeeks(1);
        List<WeeklyRepaymentRecord> priorRepayments = recordRepo.findByWeekStart(previousWeekStart);

        // 직전 주 잔여 자금 (없으면 시스템 기본자금 사용)
        BigDecimal priorRemaining = rfrRepo.findByWeekStart(previousWeekStart)
                .map(RemainingFundsReport::getRemainingFunds)
                .orElse(SystemConfig.getInstance().getInitialCapital());

        WeeklyFundsSummary wfs = WeeklyFundsSummary.calculateAndCreate(
                weekStart, investments, oe, activeMortgages, priorRepayments, priorRemaining);
        return wfsRepo.save(wfs);
    }

    /** UC-02: 잔여 자금 기록 및 보고서 생성 */
    public RemainingFundsReport requestRecordRemainingFunds(LocalDate weekStart) {
        WeeklyFundsSummary wfs = wfsRepo.findByWeekStart(weekStart)
                .orElseThrow(() -> new IllegalStateException(
                        "해당 주(" + weekStart + ")의 자금 계산이 먼저 실행되어야 합니다."));
        RemainingFundsReport rfr = RemainingFundsReport.createReport(weekStart, wfs.getAvailableFunds());
        return rfrRepo.save(rfr);
    }

    /** UC-04: 주간 자금 결산서 출력 */
    public WeeklyFundsReportView requestPrintWeeklyFundsReport(LocalDate weekStart) {
        WeeklyFundsSummary wfs = wfsRepo.findByWeekStart(weekStart)
                .orElseThrow(() -> new IllegalStateException(
                        "해당 주(" + weekStart + ")의 자금 계산이 먼저 실행되어야 합니다."));

        // 이번 주 신규 모기지
        List<Mortgage> newMortgages = wfs.getNewMortgageIds().stream()
                .map(id -> mortgageRepo.findById(id).orElse(null))
                .filter(m -> m != null)
                .collect(Collectors.toList());
        newMortgages.forEach(m -> {
            if (m.getCouple() == null) coupleRepo.findById(m.getCoupleId()).ifPresent(m::attachCouple);
        });

        // 이번 주 상환 기록 (기대 vs 실제)
        List<WeeklyRepaymentRecord> records = recordRepo.findByWeekStart(weekStart);
        List<RepaymentDiff> diffs = records.stream().map(r -> {
            BigDecimal diff = r.getActualAmount().subtract(r.getExpectedAmount());
            String coupleName = mortgageRepo.findById(r.getMortgageAccountNumber())
                    .map(m -> { if (m.getCouple() == null) coupleRepo.findById(m.getCoupleId()).ifPresent(m::attachCouple); return m; })
                    .map(m -> m.getCouple() != null ? m.getCouple().getCoupleName() : "")
                    .orElse("");
            return new RepaymentDiff(r.getMortgageAccountNumber(), coupleName,
                    r.getExpectedAmount(), r.getActualAmount(), diff);
        }).collect(Collectors.toList());

        Optional<RemainingFundsReport> rfr = rfrRepo.findByWeekStart(weekStart);

        return new WeeklyFundsReportView(weekStart, wfs, newMortgages, diffs, rfr.orElse(null));
    }

    public Optional<WeeklyFundsSummary> findSummaryByWeekStart(LocalDate weekStart) {
        return wfsRepo.findByWeekStart(weekStart);
    }

    // ─── 뷰 객체 ────────────────────────────────────────────────────────────────

    public record RepaymentDiff(
            String mortgageAccountNumber,
            String coupleName,
            BigDecimal expectedAmount,
            BigDecimal actualAmount,
            BigDecimal diff) {}

    public record WeeklyFundsReportView(
            LocalDate weekStartDate,
            WeeklyFundsSummary summary,
            List<Mortgage> newMortgages,
            List<RepaymentDiff> repaymentDiffs,
            RemainingFundsReport remainingFundsReport) {}
}
