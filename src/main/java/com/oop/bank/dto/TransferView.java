package com.oop.bank.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.oop.bank.model.Transfer;

/** One line of the transfer history as the browser sees it. */
public record TransferView(Long id, String from, String to, BigDecimal amount, String note, Instant time) {

	public static TransferView from(Transfer t) {
		return new TransferView(t.getId(), t.getFromUsername(), t.getToUsername(), t.getAmount(), t.getNote(),
				t.getCreatedAt());
	}
}
