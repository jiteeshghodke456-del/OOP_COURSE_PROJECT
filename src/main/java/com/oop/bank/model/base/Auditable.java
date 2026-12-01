package com.oop.bank.model.base;

/**
 * INTERFACE INHERITANCE: Auditable "extends" Identifiable.
 * So a class that implements Auditable must write BOTH displayName() and auditLine().
 *
 * FEATURES OF INTERFACES (Java 8+):
 *  - abstract methods  -> must be implemented (auditLine)
 *  - default methods   -> have a body, classes get it for free but may override it (auditRecord)
 *  - static methods    -> belong to the interface itself (Auditable.SEPARATOR / clean(...))
 *  - variables are automatically public static final (constants)
 */
public interface Auditable extends Identifiable {

	/** Constant: interface fields are always public static final. */
	String SEPARATOR = " | ";

	/** One line that describes what happened, for the bank's audit file. */
	String auditLine();

	/** Default method: ready-made behaviour built on top of the abstract methods. */
	default String auditRecord() {
		return getClass().getSimpleName() + SEPARATOR + displayName() + SEPARATOR + auditLine();
	}

	/** Static method: a helper that removes line breaks so one record = one line in the file. */
	static String clean(String text) {
		return text == null ? "" : text.replaceAll("[\\r\\n|]", " ");
	}
}
