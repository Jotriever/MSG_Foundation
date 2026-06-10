package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.CoupleService;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * GET  /api/couples         → findAll
 * POST /api/couples         → registerCouple (UC-08)
 * GET  /api/couples/{id}    → selectCouple
 * PATCH /api/couples/{id}/income → renewCoupleIncome (UC-09)
 */
public class CoupleHandler extends BaseHandler {

    private final CoupleService service = CoupleService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath(); // /api/couples[/{id}[/income]]

        String[] parts = path.split("/");
        // parts: ["", "api", "couples", id?, "income"?]
        boolean hasId = parts.length >= 4 && !parts[3].isEmpty();
        boolean isIncome = parts.length >= 5 && "income".equals(parts[4]);

        if ("GET".equals(method) && !hasId) {
            sendOk(ex, service.findAll());
        } else if ("POST".equals(method) && !hasId) {
            JsonObject body = parseBody(ex);
            String coupleName = body.get("coupleName").getAsString();
            String screeningId = body.has("offlineScreeningId") ? body.get("offlineScreeningId").getAsString() : "";
            BigDecimal income = body.get("weeklyGrossIncome").getAsBigDecimal();
            sendCreated(ex, service.registerCouple(coupleName, screeningId, income));
        } else if ("GET".equals(method) && hasId) {
            service.selectCouple(parts[3])
                    .ifPresentOrElse(c -> { try { sendOk(ex, c); } catch (IOException e) { throw new RuntimeException(e); } },
                            () -> { try { sendError(ex, 404, "부부를 찾을 수 없습니다: " + parts[3]); } catch (IOException e) { throw new RuntimeException(e); } });
        } else if ("PATCH".equals(method) && hasId && isIncome) {
            JsonObject body = parseBody(ex);
            BigDecimal newIncome = body.get("weeklyGrossIncome").getAsBigDecimal();
            sendOk(ex, service.renewCoupleIncome(parts[3], newIncome));
        } else {
            sendError(ex, 404, "Not Found");
        }
    }
}
