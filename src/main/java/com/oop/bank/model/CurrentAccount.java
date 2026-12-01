package com.oop.bank.model;

import java.math.BigDecimal;

import com.oop.bank.util.Money;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * A current (business) account: higher limit per transfer.
 *
 * HIERARCHICAL INHERITANCE: SavingsAccount and CurrentAccount are two children of the same parent (Account).
 * Same method names, different behaviour = POLYMORPHISM ("many forms").
 */
@Entity
@DiscriminatorValue("CURRENT")
public class CurrentAccount extends Account {

	public static final BigDecimal TRANSFER_LIMIT = Money.of(10_000); // underscores make big numbers readable

	protected CurrentAccount() {
		super();
	}

	public CurrentAccount(String username, String fullName, String passwordHash, BigDecimal openingBalance) {
		super(username, fullName, passwordHash, openingBalance);
	}

	@Override
	public String getAccountType() {
		return "CURRENT";
	}

	@Override
	public BigDecimal getTransferLimit() {
		return TRANSFER_LIMIT;
	}
}
