package com.msg.foundation.application.service;

import com.msg.foundation.domain.entity.OperatingExpense;

import java.math.BigDecimal;

/**
 * UC-12: enterOperatingExpense
 */
public class OperatingExpenseService {

    private static final OperatingExpenseService INSTANCE = new OperatingExpenseService();

    private OperatingExpenseService() {}

    public static OperatingExpenseService getInstance() { return INSTANCE; }

    /** UC-12 */
    public OperatingExpense enterOperatingExpense(BigDecimal newValue) {
        OperatingExpense oe = OperatingExpense.getInstance();
        oe.setEstimatedAnnualExpense(newValue);
        return oe;
    }

    public OperatingExpense get() { return OperatingExpense.getInstance(); }
}
