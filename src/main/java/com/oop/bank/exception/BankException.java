package com.oop.bank.exception;

/**
 * Our own exception for "this request breaks a banking rule".
 *
 * EXCEPTION CONCEPTS SHOWN HERE
 *  - CREATING YOUR OWN EXCEPTION SUBCLASS: extends RuntimeException (an "unchecked" exception).
 *      Checked exceptions (like IOException) MUST be caught or declared with "throws".
 *      Unchecked ones (RuntimeException and children) don't have to be.
 *  - CHAINED EXCEPTION: the second constructor keeps the original "cause",
 *    so a low-level IOException is not lost when we turn it into a BankException.
 *
 * SECURITY: a thrown exception stops the transfer AND rolls back the database transaction,
 * so a half-finished transfer is never saved. (A C-style "return -1" can simply be ignored.)
 */
public class BankException extends RuntimeException {

	public BankException(String message) {
		super(message); // super(...) calls the constructor of the parent class RuntimeException
	}

	public BankException(String message, Throwable cause) {
		super(message, cause); // chained exception: getCause() returns the original error
	}
}
