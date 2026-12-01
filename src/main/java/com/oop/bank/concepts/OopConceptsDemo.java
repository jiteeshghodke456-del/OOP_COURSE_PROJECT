package com.oop.bank.concepts;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * ONE-FILE TOUR OF THE JAVA SYLLABUS, using a tiny bank as the example.
 *
 * The web app (Spring Boot) already uses most OOP ideas. This file shows the remaining
 * basics in plain Java so you can run it and explain it line by line in the viva.
 *
 * RUN IT (no Maven, no Spring needed - Java runs a single source file directly):
 *     java src/main/java/com/oop/bank/concepts/OopConceptsDemo.java
 *
 * HOW JAVA RUNS THIS FILE (Unit 1.2):
 *   JDK (Java Development Kit)  = tools to WRITE Java: javac compiler, java launcher, jar, javadoc ... + the JRE
 *   JRE (Java Runtime Env.)     = what you need to RUN Java: the JVM + standard library (java.lang, java.util ...)
 *   JVM (Java Virtual Machine)  = runs the bytecode (.class files). There is a JVM for Windows, Linux, Mac...
 *   javac Demo.java  ->  Demo.class (bytecode)  ->  JVM on ANY OS runs it   = "Write once, run anywhere"
 */
public class OopConceptsDemo {

	// ===== Unit 1.6: STATIC members belong to the CLASS, shared by all objects =====
	static int accountsOpened = 0;
	static final String BANK_NAME;

	// STATIC BLOCK: runs ONCE, when the JVM first loads this class (before main)
	static {
		BANK_NAME = "SecureBank";
		System.out.println("[static block] Class loaded, bank name set to " + BANK_NAME);
	}

	public static void main(String[] args) {
		unit1Basics();
		unit2InheritanceAndPolymorphism();
		unit3Interfaces();
		unit4ExceptionsAndFiles();
	}

	// =====================================================================================
	// UNIT 1 - Java basics, classes and objects
	// =====================================================================================
	static void unit1Basics() {
		title("UNIT 1: Data types, operators, control structures, classes");

		// ----- 1.2 DATA TYPES: 8 primitive types + reference types -----
		byte age = 21;                 // 1 byte   (-128 to 127)
		short pin = 4321;              // 2 bytes
		int accountNo = 1_000_001;     // 4 bytes  (most common whole number)
		long population = 1_400_000_000L; // 8 bytes, note the L
		float rate = 3.5f;             // 4 bytes decimal, note the f
		double pi = 3.14159;           // 8 bytes decimal (NOT for money: 0.1 + 0.2 != 0.3)
		char grade = 'A';              // 2 bytes, one Unicode character
		boolean active = true;         // true / false
		String owner = "Asha";         // reference type (an object), not a primitive
		System.out.println("Types: " + age + ", " + pin + ", " + accountNo + ", " + population + ", "
				+ rate + ", " + pi + ", " + grade + ", " + active + ", " + owner);
		System.out.println("Why not double for money? 0.1 + 0.2 = " + (0.1 + 0.2));

		// ----- 1.3 OPERATORS -----
		int balance = 1000;
		int fee = 15;
		System.out.println("Arithmetic: " + (balance - fee) + ", remainder 17 % 5 = " + (17 % 5));
		System.out.println("Relational + logical: " + (balance > 500 && active));
		balance += 200;                                   // assignment operator
		String status = balance >= 1000 ? "GOLD" : "NORMAL"; // ternary operator
		System.out.println("Ternary: " + status + ", increment: " + (++accountsOpened));

		// ----- 1.3 CONTROL STRUCTURES -----
		if (balance < 0) {
			System.out.println("Overdrawn!");
		} else if (balance < 500) {
			System.out.println("Low balance");
		} else {
			System.out.println("Healthy balance: " + balance);
		}

		int menuChoice = 2;
		switch (menuChoice) {
			case 1:
				System.out.println("Switch: Deposit");
				break;
			case 2:
				System.out.println("Switch: Withdraw");
				break; // without break, it would "fall through" into the next case
			default:
				System.out.println("Switch: Unknown");
		}

		int[] deposits = { 100, 250, 75 };
		int total = 0;
		for (int i = 0; i < deposits.length; i++) {   // for loop
			total += deposits[i];
		}
		for (int d : deposits) {                      // for-each loop
			System.out.print(d + " ");
		}
		int months = 0;
		while (total < 1000) {                        // while loop: checks first
			total += 100;
			months++;
		}
		do {                                          // do-while: runs at least once
			months++;
		} while (false);
		System.out.println("| total " + total + " after " + months + " months");

		// ----- 1.4 CLASS AND OBJECT, 1.5 CONSTRUCTORS, 1.6 OVERLOADING + this -----
		Customer a = new Customer("Asha");               // object = instance of a class (new)
		Customer b = new Customer("Ravi", "ravi@mail.in"); // overloaded constructor
		a.pay(50);         // overloaded method: pay(int)
		a.pay(50, "tea");  // overloaded method: pay(int, String)
		System.out.println(a + " / " + b + " / customers created: " + Customer.count);

		// ----- 1.5 "DESTRUCTOR": Java has none. The Garbage Collector frees unused objects. -----
		// finalize() was Java's old cleanup hook. It is DEPRECATED (unreliable: may never run).
		// Today we close resources with try-with-resources instead (see Unit 4).
		new OldStyleResource();
		System.gc(); // only a REQUEST to the garbage collector, not a guarantee
	}

	// =====================================================================================
	// UNIT 2 - Inheritance and polymorphism
	// =====================================================================================
	static void unit2InheritanceAndPolymorphism() {
		title("UNIT 2: Inheritance, overriding, super, final, abstract, has-a");

		// 2.2 DYNAMIC METHOD DISPATCH: parent reference, child objects.
		// The JVM picks the overridden method of the REAL object at runtime.
		Wallet[] wallets = { new SavingsWallet("Asha", 1000), new StudentWallet("Ravi", 300), new CurrentWallet("Shop", 5000) };
		for (Wallet w : wallets) {
			System.out.println(w.describe() + " -> interest " + w.monthlyInterest());
		}

		// 2.5 The Object class: every class extends Object, so these methods always exist
		Wallet w = wallets[0];
		System.out.println("toString(): " + w + ", getClass(): " + w.getClass().getSimpleName()
				+ ", instanceof Wallet: " + (w instanceof Wallet));

		// 2.6 / 2.7 ASSOCIATION, AGGREGATION, COMPOSITION
		Branch branch = new Branch("Pune Main");
		Customer asha = new Customer("Asha");
		branch.addCustomer(asha);       // AGGREGATION: customer exists before and after the branch
		Locker locker = branch.openLocker(7); // COMPOSITION: the branch CREATES and owns its lockers
		Teller teller = new Teller("Meera");
		teller.serve(asha);             // ASSOCIATION: they just work together for a moment
		System.out.println(branch + ", " + locker);
	}

	// =====================================================================================
	// UNIT 3 - Interfaces (packages are shown in the real app: com.oop.bank.model, .service ...)
	// =====================================================================================
	static void unit3Interfaces() {
		title("UNIT 3: Interfaces (normal, functional, marker) and interface inheritance");

		Payable upi = new UpiPayment();
		upi.pay(250);
		upi.printReceipt(); // default method from the interface

		// FUNCTIONAL interface (exactly one abstract method) -> can be written as a LAMBDA
		FeeRule flatFee = amount -> 10;
		FeeRule percentFee = amount -> amount / 100;
		System.out.println("Flat fee on 5000: " + flatFee.feeFor(5000) + ", 1% fee: " + percentFee.feeFor(5000));

		// MARKER interface: no methods, it just "tags" a class
		Object payment = new UpiPayment();
		if (payment instanceof NeedsOtp) {
			System.out.println("UPI payment is tagged NeedsOtp -> ask for OTP");
		}
	}

	// =====================================================================================
	// UNIT 4 - Exceptions and files
	// =====================================================================================
	static void unit4ExceptionsAndFiles() {
		title("UNIT 4: Exceptions and file handling");

		// 4.2 try + MULTIPLE catch clauses (built-in exceptions)
		String[] inputs = { "100", "abc", null };
		for (String input : inputs) {
			try {
				int amount = Integer.parseInt(input.trim()); // input.trim() -> NullPointerException if null
				System.out.println("Parsed " + amount + ", per day = " + (amount / 0)); // ArithmeticException
			} catch (NumberFormatException e) {
				System.out.println("NumberFormatException: '" + input + "' is not a number");
			} catch (ArithmeticException | NullPointerException e) { // multi-catch with |
				System.out.println(e.getClass().getSimpleName() + " caught: " + e.getMessage());
			} finally {
				System.out.println("  finally runs every time");
			}
		}

		// 4.3 NESTED try + throw,  4.5 OWN exception,  4.6 CHAINED exception
		SimpleAccount acc = new SimpleAccount(500);
		try {
			try {
				acc.withdraw(800); // throws our own InsufficientBalanceException
			} catch (InsufficientBalanceException inner) {
				throw new IllegalStateException("Payment failed", inner); // chain: keep the original cause
			}
		} catch (IllegalStateException outer) {
			System.out.println("Outer: " + outer.getMessage() + " | cause: " + outer.getCause().getMessage());
		}

		// 4.6 / 4.7 FILE HANDLING
		String textFile = "demo-statement.txt";
		String copyFile = "demo-statement-copy.txt";

		// CHARACTER stream: WRITE text (try-with-resources closes the file automatically)
		try (PrintWriter out = new PrintWriter(new FileWriter(textFile))) {
			out.println("Statement for Asha");
			out.println("+1000 Welcome bonus");
			out.println("-250 Sent to Ravi");
		} catch (IOException e) {
			System.out.println("Could not write: " + e.getMessage());
		}

		// CHARACTER stream: READ text line by line
		try (BufferedReader in = new BufferedReader(new FileReader(textFile))) {
			String line;
			while ((line = in.readLine()) != null) {
				System.out.println("  read: " + line);
			}
		} catch (IOException e) {
			System.out.println("Could not read: " + e.getMessage());
		}

		// BYTE stream: COPY any file byte by byte
		try (FileInputStream in = new FileInputStream(textFile); FileOutputStream out = new FileOutputStream(copyFile)) {
			int b;
			int count = 0;
			while ((b = in.read()) != -1) { // read() returns one byte (0-255), or -1 at the end
				out.write(b);
				count++;
			}
			System.out.println("Byte stream copied " + count + " bytes to " + copyFile);
		} catch (IOException e) {
			System.out.println("Could not copy: " + e.getMessage());
		}

		// 4.2 UNCAUGHT exception: if nobody catches it, the JVM prints the stack trace and stops the thread.
		// Uncomment to see it:  int crash = 10 / 0;
	}

	static void title(String text) {
		System.out.println("\n========== " + text + " ==========");
	}
}

// ======================= Classes used by the demo above =======================

/** 1.4 CLASS = blueprint. 1.7 ENCAPSULATION: private fields + public methods. */
class Customer {
	static int count = 0; // static: one shared counter for ALL customers

	private final String name;   // private: only this class can see it
	private String email;
	private int spent;

	Customer(String name) {               // 1.5 CONSTRUCTOR: same name as class, no return type
		this(name, "not given");          // 3.4 CONSTRUCTOR CHAINING with this(...)
	}

	Customer(String name, String email) { // overloaded constructor
		this.name = name;                 // this.name = field, name = parameter
		this.email = email;
		count++;
	}

	void pay(int amount) {                // 1.6 METHOD OVERLOADING: same name,
		spent += amount;                  //     different parameter list
	}

	void pay(int amount, String note) {
		pay(amount);
		System.out.println(name + " paid " + amount + " for " + note);
	}

	String getName() {                    // getter = controlled read access
		return name;
	}

	@Override
	public String toString() {
		return name + " <" + email + "> spent " + spent;
	}
}

/** 1.5 finalize(): the old "destructor-like" method. Deprecated - shown only to explain it. */
class OldStyleResource {
	@SuppressWarnings({ "deprecation", "removal" })
	@Override
	protected void finalize() {
		System.out.println("[finalize] GC is cleaning an OldStyleResource (may never print!)");
	}
}

/** 2.6 ABSTRACT CLASS: has an abstract method (no body) and normal methods. Cannot do "new Wallet()". */
abstract class Wallet {
	protected final String owner;   // protected: visible to subclasses
	protected final double balance;

	Wallet(String owner, double balance) {
		this.owner = owner;
		this.balance = balance;
	}

	abstract double monthlyInterest(); // every child MUST override this

	String describe() {
		return getClass().getSimpleName() + " of " + owner;
	}

	/** 2.4 final METHOD: children can use it but can NOT override it. */
	final String bankCode() {
		return "SB-001";
	}

	@Override
	public String toString() { // overriding Object.toString()
		return owner + " has " + balance;
	}
}

/** 2.1 SINGLE inheritance: Wallet -> SavingsWallet */
class SavingsWallet extends Wallet {
	SavingsWallet(String owner, double balance) {
		super(owner, balance); // 2.3 super(...) calls the parent constructor (must be first line)
	}

	@Override
	double monthlyInterest() { // 2.2 METHOD OVERRIDING: same signature, new body
		return balance * 0.004;
	}
}

/** 2.1 MULTILEVEL inheritance: Wallet -> SavingsWallet -> StudentWallet */
class StudentWallet extends SavingsWallet {
	StudentWallet(String owner, double balance) {
		super(owner, balance);
	}

	@Override
	double monthlyInterest() {
		return super.monthlyInterest() + 1; // 2.3 super.method() reuses the parent's version + a bonus
	}

	@Override
	String describe() {
		return super.describe() + " (student, bank " + bankCode() + ")";
	}
}

/** 2.1 HIERARCHICAL: SavingsWallet and CurrentWallet both extend Wallet. 2.4 final CLASS: no children allowed. */
final class CurrentWallet extends Wallet {
	CurrentWallet(String owner, double balance) {
		super(owner, balance);
	}

	@Override
	double monthlyInterest() {
		return 0; // current accounts earn no interest
	}
}

/** 2.7 AGGREGATION (has-a, weak) + COMPOSITION (part-of, strong) */
class Branch {
	private final String name;
	private final List<Customer> customers = new ArrayList<>(); // aggregation: customers live on their own
	private final List<Locker> lockers = new ArrayList<>();     // composition: lockers exist only inside a branch

	Branch(String name) {
		this.name = name;
	}

	void addCustomer(Customer c) {
		customers.add(c); // the Customer was created OUTSIDE and is just added
	}

	Locker openLocker(int number) {
		Locker locker = new Locker(number); // the Locker is created INSIDE: if the branch goes, its lockers go
		lockers.add(locker);
		return locker;
	}

	@Override
	public String toString() {
		return "Branch " + name + " with " + customers.size() + " customer(s) and " + lockers.size() + " locker(s)";
	}
}

class Locker {
	private final int number;

	Locker(int number) {
		this.number = number;
	}

	@Override
	public String toString() {
		return "Locker #" + number;
	}
}

/** 2.6 ASSOCIATION: a Teller works with a Customer, neither owns the other. */
class Teller {
	private final String name;

	Teller(String name) {
		this.name = name;
	}

	void serve(Customer c) {
		System.out.println("Teller " + name + " serves " + c.getName());
	}
}

/** 3.5 NORMAL interface: abstract + default + static methods */
interface Receipt {
	String receiptText();

	default void printReceipt() {
		System.out.println("Receipt: " + receiptText());
	}
}

/** 3.7 INTERFACE INHERITANCE: Payable extends Receipt, so it inherits receiptText() too */
interface Payable extends Receipt {
	void pay(int amount);
}

/** 3.6 MARKER interface: empty, just a tag (like java.io.Serializable or Cloneable) */
interface NeedsOtp {
}

/** 3.6 FUNCTIONAL interface: exactly ONE abstract method -> usable with lambdas */
@FunctionalInterface
interface FeeRule {
	int feeFor(int amount);
}

/** A class can implement MANY interfaces (but extend only one class). */
class UpiPayment implements Payable, NeedsOtp {
	private int lastAmount;

	@Override
	public void pay(int amount) {
		lastAmount = amount;
		System.out.println("Paid " + amount + " by UPI");
	}

	@Override
	public String receiptText() {
		return "UPI " + lastAmount;
	}
}

/** 4.5 OWN EXCEPTION: a CHECKED exception (extends Exception) -> callers MUST handle or declare it */
class InsufficientBalanceException extends Exception {
	InsufficientBalanceException(String message) {
		super(message);
	}
}

class SimpleAccount {
	private int balance;

	SimpleAccount(int balance) {
		this.balance = balance;
	}

	/** "throws" in the signature DECLARES the exception; "throw" inside actually THROWS it. */
	void withdraw(int amount) throws InsufficientBalanceException {
		if (amount > balance) {
			throw new InsufficientBalanceException("Need " + amount + " but have only " + balance);
		}
		balance -= amount;
	}
}
