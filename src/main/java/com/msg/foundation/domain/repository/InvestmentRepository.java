package com.msg.foundation.domain.repository;

import com.msg.foundation.domain.entity.Investment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InvestmentRepository {

    private static final InvestmentRepository INSTANCE = new InvestmentRepository();
    private final Map<String, Investment> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    private InvestmentRepository() {}

    public static InvestmentRepository getInstance() { return INSTANCE; }

    public Investment save(Investment investment) {
        store.put(investment.getItemNumber(), investment);
        return investment;
    }

    public String nextId() { return String.valueOf(seq.getAndIncrement()); }

    public Optional<Investment> findByItemNumber(String itemNumber) {
        return Optional.ofNullable(store.get(itemNumber));
    }

    public List<Investment> findAll() { return new ArrayList<>(store.values()); }
}
