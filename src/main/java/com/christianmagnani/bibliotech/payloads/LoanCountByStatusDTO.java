package com.christianmagnani.bibliotech.payloads;

import com.christianmagnani.bibliotech.enums.LoanStatus;

public record LoanCountByStatusDTO(LoanStatus status, long count) {
}
