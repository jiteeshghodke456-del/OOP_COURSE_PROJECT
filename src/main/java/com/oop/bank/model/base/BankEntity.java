package com.oop.bank.model.base;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * The top of our class family. Every thing we save in the database has an id and a creation time.
 *
 * OOP CONCEPTS SHOWN HERE
 *  - ABSTRACT CLASS: you cannot write "new BankEntity()". It only exists to be extended.
 *  - INHERITANCE: Account and Transfer both "extend" this class and get id + createdAt for free.
 *      Single inheritance:      BankEntity -> Transfer
 *      Multilevel inheritance:  BankEntity -> Account -> SavingsAccount
 *      Hierarchical:            Account -> SavingsAccount AND Account -> CurrentAccount
 *  - PACKAGES + ACCESS PROTECTION: this class is in package "model.base", the subclasses are in "model".
 *      private   fields  -> only this class can touch them
 *      protected constructor -> only subclasses (even in another package) can call it with super()
 *      public    getters -> anyone can read
 */
@MappedSuperclass
public abstract class BankEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Instant createdAt;

	/** CONSTRUCTOR CHAINING: every subclass constructor ends up here through super(). */
	protected BankEntity() {
		this.createdAt = Instant.now(); // "this" = the object being built
	}

	public Long getId() {
		return id;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
