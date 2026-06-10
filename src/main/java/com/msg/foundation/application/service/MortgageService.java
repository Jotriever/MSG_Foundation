package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.*;
import com.msg.foundation.domain.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * UC-03: registerMortgage
 * UC-06: findAll
 * UC-10: selectMortgage, renewTaxAndInsurance
 */
public class MortgageService {

    private static final MortgageService INSTANCE = new MortgageService();
    private final MortgageRepository mortgageRepo = MortgageRepository.getInstance();
    private final CoupleRepository coupleRepo = CoupleRepository.getInstance();
    private final WeeklyFundsSummaryRepository wfsRepo = WeeklyFundsSummaryRepository.getInstance();

    private MortgageService() {}

    public static MortgageService getInstance() { return INSTANCE; }

    /**
     * UC-03 registerMortgage
     * weekStart: 해당 주 UC-01 결과가 있어야 함
     * rate=null 이면 SystemConfig 기본값 사용
     */
    public Mortgage registerMortgage(LocalDate weekStart, String coupleId,
                                      BigDecimal price, BigDecimal rate,
                                      BigDecimal annualTax, BigDecimal annualInsurance) {
        Couple couple = coupleRepo.findById(coupleId)
                .orElseThrow(() -> new IllegalArgumentException("부부를 찾을 수 없습니다: " + coupleId));

        WeeklyFundsSummary wfs = wfsRepo.findByWeekStart(weekStart)
                .orElseThrow(() -> new IllegalStateException(
                        "해당 주(" + weekStart + ")의 자금 계산이 먼저 실행되어야 합니다."));

        BigDecimal effectiveRate = (rate != null) ? rate : SystemConfig.getInstance().getDefaultInterestRate();

        if (price.compareTo(wfs.getAvailableFunds()) > 0) {
            throw new IllegalStateException(
                    "자금 부족: 사용가능 자금=" + wfs.getAvailableFunds() + ", 신청 가격=" + price);
        }

        String accountNumber = mortgageRepo.nextId();
        Mortgage m = new Mortgage(accountNumber, couple, price, effectiveRate, annualTax, annualInsurance);
        mortgageRepo.save(m);
        wfs.deductAvailableFunds(price, accountNumber);
        return m;
    }

    /** UC-06 */
    public List<Mortgage> findAll() {
        List<Mortgage> list = mortgageRepo.findAll();
        list.forEach(m -> {
            if (m.getCouple() == null) {
                coupleRepo.findById(m.getCoupleId()).ifPresent(m::attachCouple);
            }
        });
        return list;
    }

    public List<Mortgage> findAllActive() {
        List<Mortgage> list = mortgageRepo.findAllActive();
        list.forEach(m -> {
            if (m.getCouple() == null) {
                coupleRepo.findById(m.getCoupleId()).ifPresent(m::attachCouple);
            }
        });
        return list;
    }

    /** UC-10 selectMortgage */
    public Optional<Mortgage> selectMortgage(String accountNumber) {
        return mortgageRepo.findById(accountNumber).map(m -> {
            if (m.getCouple() == null) {
                coupleRepo.findById(m.getCoupleId()).ifPresent(m::attachCouple);
            }
            return m;
        });
    }

    /** UC-10 renewTaxAndInsurance */
    public Mortgage renewTaxAndInsurance(String accountNumber,
                                          BigDecimal newTax, BigDecimal newInsurance) {
        Mortgage m = selectMortgage(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("모기지를 찾을 수 없습니다: " + accountNumber));
        if (newTax != null) m.setAnnualRealEstateTax(newTax);
        if (newInsurance != null) m.setAnnualHomeownerInsurance(newInsurance);
        return m;
    }
}
