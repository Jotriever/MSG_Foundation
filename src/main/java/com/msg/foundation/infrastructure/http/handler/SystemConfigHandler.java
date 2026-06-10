package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.SystemConfigService;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * GET   /api/system-config  → 설정값 조회
 * PATCH /api/system-config  → changeDefaultInterestRate (UC-07)
 */
public class SystemConfigHandler extends BaseHandler {

    private final SystemConfigService service = SystemConfigService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        if ("GET".equals(method)) {
            sendOk(ex, service.get());
        } else if ("PATCH".equals(method)) {
            JsonObject body = parseBody(ex);
            if (body.has("initialCapital")) {
                sendOk(ex, service.changeInitialCapital(body.get("initialCapital").getAsBigDecimal()));
            } else {
                BigDecimal newRate = body.get("defaultInterestRate").getAsBigDecimal();
                sendOk(ex, service.changeDefaultInterestRate(newRate));
            }
        } else {
            sendError(ex, 405, "Method Not Allowed");
        }
    }
}
