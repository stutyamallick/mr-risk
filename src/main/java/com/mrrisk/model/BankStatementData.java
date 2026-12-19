package com.mrrisk.model;

import java.math.BigDecimal;
import java.util.List;

public record BankStatementData(
        String accountHolder,
        String currency,
        BigDecimal openingBalance,
        BigDecimal closingBalance,
        List<BankTransaction> transactions) {
}
