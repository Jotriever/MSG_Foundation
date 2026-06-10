package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.Couple;
import com.msg.foundation.domain.repository.CoupleRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * UC-08: registerCouple
 * UC-09: selectCouple, renewCoupleIncome
 */
public class CoupleService {

    private static final CoupleService INSTANCE = new CoupleService();
    private final CoupleRepository repo = CoupleRepository.getInstance();

    private CoupleService() {}

    public static CoupleService getInstance() { return INSTANCE; }

    /** UC-08 */
    public Couple registerCouple(String coupleName, String offlineScreeningId,
                                  BigDecimal weeklyGrossIncome) {
        String id = repo.nextId();
        Couple c = new Couple(id, coupleName, offlineScreeningId, weeklyGrossIncome);
        return repo.save(c);
    }

    /** UC-09 selectCouple */
    public Optional<Couple> selectCouple(String coupleId) {
        return repo.findById(coupleId);
    }

    /** UC-09 renewCoupleIncome */
    public Couple renewCoupleIncome(String coupleId, BigDecimal newIncome) {
        Couple c = repo.findById(coupleId)
                .orElseThrow(() -> new IllegalArgumentException("부부를 찾을 수 없습니다: " + coupleId));
        c.setWeeklyGrossIncome(newIncome);
        return c;
    }

    public List<Couple> findAll() { return repo.findAll(); }
}
