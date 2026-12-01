package com.oop.bank.dto;

import java.math.BigDecimal;

import com.oop.bank.model.Account;

/**
 * What we send back to the browser about an account.
 *
 * SECURITY IDEA: NEVER RETURN THE ENTITY DIRECTLY
 * The Account entity contains passwordHash. By copying only safe fields into
 * this record, the hash can never leak in a JSON response by mistake.
 */
public record AccountView(String username, String fullName, String accountType,
		BigDecimal transferLimit, BigDecimal balance) {

	public static AccountView from(Account account) {
		// getAccountType() and getTransferLimit() are abstract in Account:
		// the Savings or Current version runs, depending on the real object (runtime polymorphism).
		return new AccountView(account.getUsername(), account.getFullName(), account.getAccountType(),
				account.getTransferLimit(), account.getBalance());
	}
}
