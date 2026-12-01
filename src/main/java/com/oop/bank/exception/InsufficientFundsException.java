package com.oop.bank.exception;

import java.math.BigDecimal;

import com.oop.bank.util.Money;

/**
 * A more specific exception: an exception class can extend ANOTHER exception class.
 * Hierarchy:  Throwable -> Exception -> RuntimeException -> BankException -> InsufficientFundsException
 *
 * It also carries extra data (balance and requested amount) that a plain message could not.
 */
public class InsufficientFundsException extends BankException {

	private final BigDecimal balance;
	private final BigDecimal requested;

	public InsufficientFundsException(BigDecimal balance, BigDecimal requested) {
		super("Insufficient funds: you have " + Money.format(balance) + " but tried to send " + Money.format(requested) + ".");
		this.balance = balance;
		this.requested = requested;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public BigDecimal getRequested() {
		return requested;
	}
}
