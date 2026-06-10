package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.RepaymentService;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * GET  /api/repayments/expected?weekStart=  → 기대 상환액 목록 (UC-11 화면 표시)
 * POST /api/repayments                      → enterActualRepayment (UC-11)
 * GET  /api/repayments?weekStart=           → 해당 주 상환 기록 목록
 */
public class RepaymentHandler extends BaseHandler {

    private final RepaymentService service = RepaymentService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        boolean isExpected = parts.length >= 4 && "expected".equals(parts[3]);

        if ("GET".equals(method) && isExpected) {
            Map<String, String> q = parseQuery(ex);
            LocalDate weekStart = LocalDate.parse(q.getOrDefault("weekStart", LocalDate.now().toString()));
            sendOk(ex, service.getExpectedRepayments(weekStart));
        } else if ("GET".equals(method)) {
            Map<String, String> q = parseQuery(ex);
            LocalDate weekStart = LocalDate.parse(q.getOrDefault("weekStart", LocalDate.now().toString()));
            sendOk(ex, service.findByWeekStart(weekStart));
        } else if ("POST".equals(method)) {
            JsonObject body = parseBody(ex);
            String accountNumber = body.get("mortgageAccountNumber").getAsString();
            LocalDate weekStart = LocalDate.parse(body.get("weekStart").getAsString());
            BigDecimal actualAmount = body.get("actualAmount").getAsBigDecimal();
            String recordedBy = body.has("recordedBy") ? body.get("recordedBy").getAsString() : "자금집행관리자";
            sendCreated(ex, service.enterActualRepayment(accountNumber, weekStart, actualAmount, recordedBy));
        } else {
            sendError(ex, 404, "Not Found");
        }
    }
}
