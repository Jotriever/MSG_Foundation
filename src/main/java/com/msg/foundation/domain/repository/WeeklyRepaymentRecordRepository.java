package com.msg.foundation.domain.repository;

import com.msg.foundation.domain.entity.WeeklyRepaymentRecord;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class WeeklyRepaymentRecordRepository {

    private static final WeeklyRepaymentRecordRepository INSTANCE = new WeeklyRepaymentRecordRepository();
    private final Map<String, WeeklyRepaymentRecord> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    private WeeklyRepaymentRecordRepository() {}

    public static WeeklyRepaymentRecordRepository getInstance() { return INSTANCE; }

    public WeeklyRepaymentRecord save(WeeklyRepaymentRecord record) {
        store.put(record.getRecordId(), record);
        return record;
    }

    public String nextId() { return String.valueOf(seq.getAndIncrement()); }

    public Optional<WeeklyRepaymentRecord> findById(String recordId) {
        return Optional.ofNullable(store.get(recordId));
    }

    public List<WeeklyRepaymentRecord> findByWeekStart(LocalDate weekStart) {
        return store.values().stream()
                .filter(r -> r.getWeekStartDate().equals(weekStart))
                .collect(Collectors.toList());
    }

    public List<WeeklyRepaymentRecord> findAll() { return new ArrayList<>(store.values()); }
}
