package net.gironcesar.banking_app.dto;

import java.math.BigDecimal;

public record AccountDto(
        Long id,
        String accountHolderName,
        BigDecimal balance) {
}
