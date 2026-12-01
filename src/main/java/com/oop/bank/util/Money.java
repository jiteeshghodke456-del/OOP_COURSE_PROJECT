package com.oop.bank.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Small helper for money values.
 *
 * OOP CONCEPTS SHOWN HERE
 *  - final CLASS: "final" means nobody can extend (inherit from) Money.
 *    Like java.lang.String, which is final so nobody can make a fake String subclass.
 *  - PRIVATE CONSTRUCTOR: nobody can create a Money object; we only use its static methods.
 *  - STATIC MEMBERS: belong to the class, not to an object. Called as Money.of(...).
 *  - METHOD OVERLOADING (compile-time polymorphism): three methods called "of" with
 *    different parameters. The compiler picks the right one from the arguments.
 *
 * SECURITY: money is always BigDecimal with exactly 2 decimal places, never double.
 */
public final class Money {

	/** static final = a constant shared by the whole program. */
	public static final BigDecimal ZERO = new BigDecimal("0.00");

	private Money() {
		// no objects allowed
	}

	/** Money.of("99.50") */
	public static BigDecimal of(String amount) {
		return new BigDecimal(amount).setScale(2, RoundingMode.UNNECESSARY);
	}

	/** Money.of(500) -> 500.00 */
	public static BigDecimal of(long rupees) {
		return BigDecimal.valueOf(rupees).setScale(2);
	}

	/** Money.of(10, 50) -> 10.50 */
	public static BigDecimal of(long rupees, int paise) {
		return of(rupees).add(BigDecimal.valueOf(paise, 2));
	}

	/** 1234.5 -> "₹1,234.50" */
	public static String format(BigDecimal amount) {
		return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(amount);
	}
}
