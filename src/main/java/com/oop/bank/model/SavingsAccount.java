package com.oop.bank.model;

import java.math.BigDecimal;

import com.oop.bank.util.Money;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * A personal savings account: smaller limit per transfer, for safety.
 *
 * MULTILEVEL INHERITANCE: BankEntity -> Account -> SavingsAccount
 * METHOD OVERRIDING: gives its own body to the abstract methods of Account.
 */
@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends Account {

	public static final BigDecimal TRANSFER_LIMIT = Money.of(500);

	protected SavingsAccount() {
		super();
	}

	/**
	 * CONSTRUCTOR CHAINING inside the same class with this(...):
	 * the short constructor passes on to the long one with a default opening balance.
	 */
	public SavingsAccount(String username, String fullName, String passwordHash) {
		this(username, fullName, passwordHash, Money.ZERO);
	}

	/** ...and the long one passes on to the parent class with super(...). */
	public SavingsAccount(String username, String fullName, String passwordHash, BigDecimal openingBalance) {
		super(username, fullName, passwordHash, openingBalance);
	}

	@Override
	public String getAccountType() {
		return "SAVINGS";
	}

	@Override
	public BigDecimal getTransferLimit() {
		return TRANSFER_LIMIT;
	}
}
