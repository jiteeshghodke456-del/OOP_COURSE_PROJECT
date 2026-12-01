package com.oop.bank.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Data the browser sends to transfer money.
 *
 * Notice what is NOT here: the sender. The sender is always the logged-in user
 * (taken from the security context on the server). If the browser could say
 * "send FROM alice", anyone could empty Alice's account. (The original code had this bug.)
 */
public record TransferRequest(

		@NotBlank
		@Size(max = 20)
		String toUsername,

		// Amount rules: not empty, at least 0.01, at most 1,000,000, and max 2 decimal places.
		// This blocks negative amounts (a classic trick to "pull" money from someone else).
		@NotNull
		@DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
		@DecimalMax(value = "1000000.00", message = "Amount is too large")
		@Digits(integer = 7, fraction = 2, message = "Use at most 2 decimal places")
		BigDecimal amount,

		@Size(max = 100, message = "Note is too long")
		String note) {
}
