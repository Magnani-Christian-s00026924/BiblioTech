package com.christianmagnani.bibliotech.payloads;

import java.math.BigDecimal;

public record MonthlyFinesDTO(String month, long count, BigDecimal total) {
}
