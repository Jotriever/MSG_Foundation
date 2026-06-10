package com.msg.foundation.domain.repository;

import com.msg.foundation.domain.entity.Couple;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class CoupleRepository {

    private static final CoupleRepository INSTANCE = new CoupleRepository();
    private final Map<String, Couple> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    private CoupleRepository() {}

    public static CoupleRepository getInstance() { return INSTANCE; }

    public Couple save(Couple couple) {
        store.put(couple.getCoupleId(), couple);
        return couple;
    }

    public String nextId() { return String.valueOf(seq.getAndIncrement()); }

    public Optional<Couple> findById(String coupleId) {
        return Optional.ofNullable(store.get(coupleId));
    }

    public List<Couple> findAll() { return new ArrayList<>(store.values()); }
}
