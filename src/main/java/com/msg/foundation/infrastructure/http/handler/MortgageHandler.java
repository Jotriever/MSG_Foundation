package com.msg.foundation.infrastructure.http.handler;

import com.google.gson.JsonObject;
import com.msg.foundation.application.service.MortgageService;
import com.msg.foundation.domain.entity.Mortgage;
import com.msg.foundation.infrastructure.http.BaseHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * GET  /api/mortgages              → findAll (UC-06)
 * POST /api/mortgages              → registerMortgage (UC-03)
 * GET  /api/mortgages/{id}         → selectMortgage
 * PATCH /api/mortgages/{id}/escrow → renewTaxAndInsurance (UC-10)
 */
public class MortgageHandler extends BaseHandler {

    private final MortgageService service = MortgageService.getInstance();

    @Override
    protected void route(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        String[] parts = path.split("/");
        boolean hasId = parts.length >= 4 && !parts[3].isEmpty();
        boolean isEscrow = parts.length >= 5 && "escrow".equals(parts[4]);

        if ("GET".equals(method) && !hasId) {
            sendOk(ex, toSummaryList(service.findAll()));
        } else if ("POST".equals(method) && !hasId) {
            JsonObject body = parseBody(ex);
            LocalDate weekStart = LocalDate.parse(body.get("weekStart").getAsString());
            String coupleId = body.get("coupleId").getAsString();
            BigDecimal price = body.get("originalPurchasePrice").getAsBigDecimal();
            BigDecimal rate = body.has("annualInterestRate") && !body.get("annualInterestRate").isJsonNull()
                    ? body.get("annualInterestRate").getAsBigDecimal() : null;
            BigDecimal tax = body.get("annualRealEstateTax").getAsBigDecimal();
            BigDecimal insurance = body.get("annualHomeownerInsurance").getAsBigDecimal();
            sendCreated(ex, toSummary(service.registerMortgage(weekStart, coupleId, price, rate, tax, insurance)));
        } else if ("GET".equals(method) && hasId) {
            service.selectMortgage(parts[3])
                    .ifPresentOrElse(
                            m -> { try { sendOk(ex, toSummary(m)); } catch (IOException e) { throw new RuntimeException(e); } },
                            () -> { try { sendError(ex, 404, "모기지를 찾을 수 없습니다: " + parts[3]); } catch (IOException e) { throw new RuntimeException(e); } });
        } else if ("PATCH".equals(method) && hasId && isEscrow) {
            JsonObject body = parseBody(ex);
            BigDecimal newTax = body.has("annualRealEstateTax") ? body.get("annualRealEstateTax").getAsBigDecimal() : null;
            BigDecimal newIns = body.has("annualHomeownerInsurance") ? body.get("annualHomeownerInsurance").getAsBigDecimal() : null;
            sendOk(ex, toSummary(service.renewTaxAndInsurance(parts[3], newTax, newIns)));
        } else {
            sendError(ex, 404, "Not Found");
        }
    }

    /** Mortgage → JSON-safe DTO (transient couple 필드 대신 계산값 포함) */
    private Map<String, Object> toSummary(Mortgage m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("accountNumber", m.getAccountNumber());
        map.put("coupleId", m.getCoupleId());
        map.put("coupleName", m.getCouple() != null ? m.getCouple().getCoupleName() : "");
        map.put("originalPurchasePrice", m.getOriginalPurchasePrice());
        map.put("annualInterestRate", m.getAnnualInterestRate());
        map.put("weeklyPIPayment", m.getWeeklyPIPayment());
        map.put("annualRealEstateTax", m.getAnnualRealEstateTax());
        map.put("annualHomeownerInsurance", m.getAnnualHomeownerInsurance());
        map.put("fullWeeklyPayment", m.calculateFullWeeklyPayment());
        map.put("expectedWeeklyRepayment", m.calculateExpectedRepayment());
        map.put("msgSubsidy", m.calculateSubsidy());
        map.put("issueDate", m.getIssueDate().toString());
        map.put("status", m.getStatus().name());
        return map;
    }

    private List<Map<String, Object>> toSummaryList(List<Mortgage> list) {
        return list.stream().map(this::toSummary).collect(Collectors.toList());
    }
}
