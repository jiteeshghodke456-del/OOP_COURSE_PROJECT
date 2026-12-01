package com.oop.bank.model.base;

/**
 * INTERFACE = a contract. "Anything that is Identifiable MUST have a displayName() method."
 * An interface says WHAT to do, the class decides HOW.
 *
 * A class can extend only ONE class but implement MANY interfaces
 * (this is how Java gets multiple inheritance without the confusion).
 */
public interface Identifiable {

	/** Abstract method: no body here, every implementing class must write one. */
	String displayName();
}
