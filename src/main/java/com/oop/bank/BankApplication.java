package com.oop.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starting point of the program.
 *
 * WHY JAVA FOR FINTECH? (overview - each idea is explained again where it is used)
 *
 *  1. Strong static typing   - the compiler rejects many mistakes before the program ever runs
 *                              (you cannot pass a String where an amount is expected).
 *  2. BigDecimal             - exact decimal maths for money. double/float give 0.1 + 0.2 = 0.30000000000000004.
 *  3. Memory safety          - no pointers and automatic garbage collection, so there are no
 *                              buffer overflows or "use after free" bugs that attackers love in C/C++.
 *  4. Encapsulation (OOP)    - fields are private; a balance can only change through methods that check the rules.
 *  5. Transactions + locking - a transfer is all-or-nothing, and two transfers can never corrupt the same balance.
 *  6. Mature security libs   - Spring Security gives tested password hashing (BCrypt) and access control.
 *  7. Checked validation     - Bean Validation annotations reject bad input at the door.
 *  8. Exceptions             - errors cannot be silently ignored the way an error code can.
 *
 * Read the classes in this order: model -> repository -> service -> controller -> config.
 */
@SpringBootApplication
public class BankApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankApplication.class, args);
	}
}
