package com.msg.foundation.domain.repository;

import com.msg.foundation.domain.entity.RemainingFundsReport;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class RemainingFundsReportRepository {

    private static final RemainingFundsReportRepository INSTANCE = new RemainingFundsReportRepository();
    private final Map<LocalDate, RemainingFundsReport> store = new ConcurrentHashMap<>();

    private RemainingFundsReportRepository() {}

    public static RemainingFundsReportRepository getInstance() { return INSTANCE; }

    public RemainingFundsReport save(RemainingFundsReport report) {
        store.put(report.getWeekStartDate(), report);
        return report;
    }

    public Optional<RemainingFundsReport> findByWeekStart(LocalDate weekStart) {
        return Optional.ofNullable(store.get(weekStart));
    }

    public List<RemainingFundsReport> findAll() { return new ArrayList<>(store.values()); }
}
