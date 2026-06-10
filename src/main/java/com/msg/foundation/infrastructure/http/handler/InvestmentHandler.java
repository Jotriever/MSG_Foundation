package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.InvestmentService;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * GET   /api/investments       → findAll (UC-05)
 * POST  /api/investments       → createInvestment (UC-13)
 * PATCH /api/investments/{id}  → enterInvestmentReturn (UC-13)
 */
public class InvestmentHandler extends BaseHandler {

    private final InvestmentService service = InvestmentService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        boolean hasId = parts.length >= 4 && !parts[3].isEmpty();

        if ("GET".equals(method) && !hasId) {
            sendOk(ex, service.findAll());
        } else if ("POST".equals(method) && !hasId) {
            JsonObject body = parseBody(ex);
            String itemName = body.get("itemName").getAsString();
            BigDecimal annualReturn = body.get("estimatedAnnualReturn").getAsBigDecimal();
            sendCreated(ex, service.createInvestment(itemName, annualReturn));
        } else if ("PATCH".equals(method) && hasId) {
            JsonObject body = parseBody(ex);
            BigDecimal newReturn = body.get("estimatedAnnualReturn").getAsBigDecimal();
            sendOk(ex, service.enterInvestmentReturn(parts[3], newReturn));
        } else {
            sendError(ex, 404, "Not Found");
        }
    }
}
