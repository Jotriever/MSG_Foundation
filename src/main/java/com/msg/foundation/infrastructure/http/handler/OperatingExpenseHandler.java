package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.OperatingExpenseService;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * GET /api/operating-expense  → 현재 운영비 조회
 * PUT /api/operating-expense  → enterOperatingExpense (UC-12)
 */
public class OperatingExpenseHandler extends BaseHandler {

    private final OperatingExpenseService service = OperatingExpenseService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("GET".equals(method)) {
            sendOk(ex, service.get());
        } else if ("PUT".equals(method)) {
            JsonObject body = parseBody(ex);
            BigDecimal newValue = body.get("estimatedAnnualExpense").getAsBigDecimal();
            sendOk(ex, service.enterOperatingExpense(newValue));
        } else {
            sendError(ex, 405, "Method Not Allowed");
        }
    }
}
