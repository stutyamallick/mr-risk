package com.mrrisk.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BankTransaction(
        LocalDate date,
        String description,
        BigDecimal amount,
        String direction,
        String category,
        String accountTransferHint,
        String subcategory,
        String recurrence) {
}
