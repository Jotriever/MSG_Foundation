package com.msg.foundation.domain.repository;

import com.msg.foundation.domain.entity.Mortgage;
import com.msg.foundation.domain.entity.MortgageStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class MortgageRepository {

    private static final MortgageRepository INSTANCE = new MortgageRepository();
    private final Map<String, Mortgage> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    private MortgageRepository() {}

    public static MortgageRepository getInstance() { return INSTANCE; }

    public Mortgage save(Mortgage mortgage) {
        store.put(mortgage.getAccountNumber(), mortgage);
        return mortgage;
    }

    public String nextId() { return String.valueOf(seq.getAndIncrement()); }

    public Optional<Mortgage> findById(String accountNumber) {
        return Optional.ofNullable(store.get(accountNumber));
    }

    public List<Mortgage> findAll() { return new ArrayList<>(store.values()); }

    public List<Mortgage> findAllActive() {
        return store.values().stream()
                .filter(m -> m.getStatus() == MortgageStatus.ACTIVE)
                .collect(Collectors.toList());
    }
}
