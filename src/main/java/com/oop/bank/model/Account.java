package com.oop.bank.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.oop.bank.exception.BankException;
import com.oop.bank.exception.InsufficientFundsException;
import com.oop.bank.model.base.BankEntity;
import com.oop.bank.model.base.Identifiable;
import com.oop.bank.util.Money;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Version;

/**
 * A bank account. One account = one user of the app.
 *
 * OOP CONCEPTS SHOWN HERE
 *  - ABSTRACT CLASS with ABSTRACT METHODS: getAccountType() and getTransferLimit() have no body.
 *    SavingsAccount and CurrentAccount MUST write them (method overriding).
 *  - INHERITANCE: extends BankEntity (gets id + createdAt) and implements the Identifiable interface.
 *  - ENCAPSULATION: all fields are private and there is NO setBalance(). Money only changes
 *    through deposit() and withdraw(), which check the rules every time.
 *  - final METHOD: withdraw() is final, so a subclass can NOT override it and skip the balance check.
 *  - DYNAMIC METHOD DISPATCH (runtime polymorphism): withdraw() calls getTransferLimit().
 *    Java decides AT RUNTIME whether to run the Savings or the Current version,
 *    depending on the real object, even though the variable type is just "Account".
 *  - OBJECT CLASS: every class secretly extends java.lang.Object. We override three of its
 *    methods: toString(), equals() and hashCode().
 *
 * DATABASE: SINGLE_TABLE inheritance = all accounts in one table, with a column
 * "account_type" that says SAVINGS or CURRENT.
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type")
public abstract class Account extends BankEntity implements Identifiable {

	/** Login name, also the "address" other people send money to. */
	@Column(unique = true, nullable = false, length = 20)
	private String username;

	@Column(nullable = false, length = 60)
	private String fullName;

	/** SECURITY: only a BCrypt hash of the password is stored, never the password itself. */
	@Column(nullable = false, length = 100)
	private String passwordHash;

	/**
	 * SECURITY: BigDecimal for money. double cannot store 0.10 exactly;
	 * scale = 2 means exactly two digits after the decimal point.
	 */
	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal balance;

	/**
	 * SECURITY: optimistic locking. JPA increases this number on every update.
	 * If two requests try to save from the same old version, the second one fails
	 * instead of silently overwriting the first ("lost update" bug).
	 */
	@Version
	private Long version;

	/** JPA needs an empty constructor to load rows from the database. */
	protected Account() {
		super();
	}

	/** protected: only subclasses can call this, through super(...). */
	protected Account(String username, String fullName, String passwordHash, BigDecimal openingBalance) {
		super(); // CONSTRUCTOR CHAINING: runs BankEntity() first (sets createdAt)
		this.username = username; // "this.username" = the field, "username" = the parameter
		this.fullName = fullName;
		this.passwordHash = passwordHash;
		this.balance = openingBalance;
	}

	// ---------- abstract methods: each subclass gives its own answer ----------

	/** "SAVINGS" or "CURRENT" */
	public abstract String getAccountType();

	/** The biggest amount this kind of account may send in ONE transfer. */
	public abstract BigDecimal getTransferLimit();

	// ---------- the only two ways to change the balance ----------

	public void deposit(BigDecimal amount) {
		requirePositive(amount);
		balance = balance.add(amount);
	}

	public final void withdraw(BigDecimal amount) {
		requirePositive(amount);
		// Dynamic method dispatch: getTransferLimit() of the REAL object (Savings or Current) runs here.
		if (amount.compareTo(getTransferLimit()) > 0) {
			throw new BankException("A " + getAccountType().toLowerCase() + " account can send at most "
					+ Money.format(getTransferLimit()) + " per transfer.");
		}
		// compareTo is the right way to compare BigDecimals (equals() also compares scale: 1.0 vs 1.00)
		if (balance.compareTo(amount) < 0) {
			throw new InsufficientFundsException(balance, amount);
		}
		balance = balance.subtract(amount);
	}

	private static void requirePositive(BigDecimal amount) {
		if (amount == null || amount.signum() <= 0) {
			throw new BankException("Amount must be greater than zero.");
		}
	}

	// ---------- interface method ----------

	@Override
	public String displayName() {
		return fullName + " (@" + username + ")";
	}

	// ---------- methods overridden from java.lang.Object ----------

	/** Used when you print the object. Notice: no password hash in here! */
	@Override
	public String toString() {
		return getAccountType() + " account " + displayName() + ", balance " + Money.format(balance);
	}

	/** Two Account objects are "equal" if they have the same username (it is unique). */
	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Account account)) {
			return false;
		}
		return Objects.equals(username, account.username);
	}

	/** Rule: if equals() is overridden, hashCode() must be too (HashMap/HashSet depend on it). */
	@Override
	public int hashCode() {
		return Objects.hashCode(username);
	}

	// ---------- getters only (read access) ----------

	public String getUsername() { return username; }
	public String getFullName() { return fullName; }
	public String getPasswordHash() { return passwordHash; }
	public BigDecimal getBalance() { return balance; }
}
