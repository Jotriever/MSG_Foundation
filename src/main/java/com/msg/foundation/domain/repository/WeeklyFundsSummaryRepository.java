package com.msg.foundation.domain.repository;

import com.msg.foundation.domain.entity.WeeklyFundsSummary;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class WeeklyFundsSummaryRepository {

    private static final WeeklyFundsSummaryRepository INSTANCE = new WeeklyFundsSummaryRepository();
    private final Map<LocalDate, WeeklyFundsSummary> store = new ConcurrentHashMap<>();

    private WeeklyFundsSummaryRepository() {}

    public static WeeklyFundsSummaryRepository getInstance() { return INSTANCE; }

    public WeeklyFundsSummary save(WeeklyFundsSummary wfs) {
        store.put(wfs.getWeekStartDate(), wfs);
        return wfs;
    }

    public Optional<WeeklyFundsSummary> findByWeekStart(LocalDate weekStart) {
        return Optional.ofNullable(store.get(weekStart));
    }

    public List<WeeklyFundsSummary> findAll() { return new ArrayList<>(store.values()); }
}
