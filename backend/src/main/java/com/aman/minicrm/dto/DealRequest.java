package com.aman.minicrm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DealRequest(
        @NotNull Long accountId,
        Long contactId,
        Long ownerId, // optional: defaults to the caller; only admins may assign someone else
        @NotBlank @Size(max = 200) String title,
        @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        LocalDate expectedCloseDate) {
}