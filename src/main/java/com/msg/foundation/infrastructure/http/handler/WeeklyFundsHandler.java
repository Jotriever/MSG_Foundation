package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.WeeklyFundsService;
import com.msg.foundation.domain.entity.Mortgage;
import com.msg.foundation.domain.entity.WeeklyFundsSummary;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * POST /api/weekly-funds/calculate  → UC-01
 * POST /api/weekly-funds/remaining  → UC-02
 * GET  /api/weekly-funds/report     → UC-04 (?weekStart=YYYY-MM-DD)
 * GET  /api/weekly-funds/summary    → 조회 (?weekStart=YYYY-MM-DD)
 */
public class WeeklyFundsHandler extends BaseHandler {

    private final WeeklyFundsService service = WeeklyFundsService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath(); // /api/weekly-funds/{action}
        String[] parts = path.split("/");
        String action = parts.length >= 4 ? parts[3] : "";

        switch (action) {
            case "calculate" -> {
                if (!"POST".equals(method)) { sendError(ex, 405, "POST only"); return; }
                JsonObject body = parseBody(ex);
                LocalDate weekStart = LocalDate.parse(body.get("weekStart").getAsString());
                sendCreated(ex, toSummaryMap(service.requestWeeklyFundsCalculation(weekStart)));
            }
            case "remaining" -> {
                if (!"POST".equals(method)) { sendError(ex, 405, "POST only"); return; }
                JsonObject body = parseBody(ex);
                LocalDate weekStart = LocalDate.parse(body.get("weekStart").getAsString());
                sendCreated(ex, service.requestRecordRemainingFunds(weekStart));
            }
            case "report" -> {
                if (!"GET".equals(method)) { sendError(ex, 405, "GET only"); return; }
                Map<String, String> q = parseQuery(ex);
                LocalDate weekStart = LocalDate.parse(q.getOrDefault("weekStart", LocalDate.now().toString()));
                WeeklyFundsService.WeeklyFundsReportView view = service.requestPrintWeeklyFundsReport(weekStart);
                sendOk(ex, toReportMap(view));
            }
            case "summary" -> {
                if (!"GET".equals(method)) { sendError(ex, 405, "GET only"); return; }
                Map<String, String> q = parseQuery(ex);
                LocalDate weekStart = LocalDate.parse(q.getOrDefault("weekStart", LocalDate.now().toString()));
                service.findSummaryByWeekStart(weekStart)
                        .ifPresentOrElse(
                                wfs -> { try { sendOk(ex, toSummaryMap(wfs)); } catch (IOException e) { throw new RuntimeException(e); } },
                                () -> { try { sendError(ex, 404, "해당 주 자금 계산 결과가 없습니다."); } catch (IOException e) { throw new RuntimeException(e); } });
            }
            default -> sendError(ex, 404, "Not Found");
        }
    }

    private Map<String, Object> toSummaryMap(WeeklyFundsSummary wfs) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("weekStartDate", wfs.getWeekStartDate().toString());
        m.put("weeklyInvestmentReturn", wfs.getWeeklyInvestmentReturn());
        m.put("weeklyOperatingExpense", wfs.getWeeklyOperatingExpense());
        m.put("weeklyRepaymentIncome", wfs.getWeeklyRepaymentIncome());
        m.put("weeklySubsidyExpense", wfs.getWeeklySubsidyExpense());
        m.put("availableFunds", wfs.getAvailableFunds());
        m.put("newMortgageIds", wfs.getNewMortgageIds());
        return m;
    }

    private Map<String, Object> toReportMap(WeeklyFundsService.WeeklyFundsReportView view) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("weekStartDate", view.weekStartDate().toString());
        m.put("summary", toSummaryMap(view.summary()));
        m.put("newMortgages", view.newMortgages().stream().map(this::mortgageBrief).collect(Collectors.toList()));
        m.put("repaymentDiffs", view.repaymentDiffs());
        m.put("remainingFundsReport", view.remainingFundsReport());
        return m;
    }

    private Map<String, Object> mortgageBrief(Mortgage mg) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("accountNumber", mg.getAccountNumber());
        map.put("coupleId", mg.getCoupleId());
        map.put("coupleName", mg.getCouple() != null ? mg.getCouple().getCoupleName() : "");
        map.put("originalPurchasePrice", mg.getOriginalPurchasePrice());
        map.put("issueDate", mg.getIssueDate().toString());
        return map;
    }
}
