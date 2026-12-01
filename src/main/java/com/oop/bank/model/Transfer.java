package com.oop.bank.model;

import java.math.BigDecimal;

import com.oop.bank.model.base.Auditable;
import com.oop.bank.model.base.BankEntity;
import com.oop.bank.util.Money;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/**
 * A record of one money transfer (the bank's "ledger").
 *
 * OOP CONCEPTS SHOWN HERE
 *  - SINGLE INHERITANCE: Transfer extends BankEntity.
 *  - INTERFACE: implements Auditable, so it must provide displayName() and auditLine().
 *  - ASSOCIATION: a Transfer is linked to two accounts (sender and receiver), but it does not
 *    own them. Deleting a transfer would not delete the accounts. (Weak "uses-a" relationship.)
 *
 * SECURITY: IMMUTABLE AUDIT TRAIL. Fields are set once in the constructor and there are
 * no setters, so the program cannot rewrite history later.
 */
@Entity
public class Transfer extends BankEntity implements Auditable {

	@Column(nullable = false, length = 20)
	private String fromUsername;

	@Column(nullable = false, length = 20)
	private String toUsername;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Column(length = 100)
	private String note;

	protected Transfer() {
		super();
	}

	public Transfer(Account from, Account to, BigDecimal amount, String note) {
		super();
		this.fromUsername = from.getUsername();
		this.toUsername = to.getUsername();
		this.amount = amount;
		this.note = note;
	}

	@Override
	public String displayName() {
		return "Transfer #" + getId();
	}

	@Override
	public String auditLine() {
		return getCreatedAt() + Auditable.SEPARATOR + fromUsername + " -> " + toUsername
				+ Auditable.SEPARATOR + Money.format(amount) + Auditable.SEPARATOR + Auditable.clean(note);
	}

	public String getFromUsername() { return fromUsername; }
	public String getToUsername() { return toUsername; }
	public BigDecimal getAmount() { return amount; }
	public String getNote() { return note; }
}
