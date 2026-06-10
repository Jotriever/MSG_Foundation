package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.Investment;
import com.msg.foundation.domain.repository.InvestmentRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * UC-05: listing, UC-13: enterInvestmentReturn / createInvestment
 */
public class InvestmentService {

    private static final InvestmentService INSTANCE = new InvestmentService();
    private final InvestmentRepository repo = InvestmentRepository.getInstance();

    private InvestmentService() {}

    public static InvestmentService getInstance() { return INSTANCE; }

    /** UC-05 */
    public List<Investment> findAll() { return repo.findAll(); }

    public Optional<Investment> selectInvestment(String itemNumber) {
        return repo.findByItemNumber(itemNumber);
    }

    /** UC-13 enterInvestmentReturn */
    public Investment enterInvestmentReturn(String itemNumber, BigDecimal newReturn) {
        Investment i = repo.findByItemNumber(itemNumber)
                .orElseThrow(() -> new IllegalArgumentException("투자 항목을 찾을 수 없습니다: " + itemNumber));
        i.setEstimatedAnnualReturn(newReturn);
        return i;
    }

    /** UC-13 createInvestment */
    public Investment createInvestment(String itemName, BigDecimal estimatedAnnualReturn) {
        String id = repo.nextId();
        Investment i = new Investment(id, itemName, estimatedAnnualReturn);
        return repo.save(i);
    }
}
