package bank.model;                                   // [Unit 3.1] PACKAGE: this file lives in bank/model

import java.math.BigDecimal;                         // [Unit 3.3] IMPORTING standard packages
import java.util.ArrayList;
import java.util.List;

import bank.exceptions.InsufficientBalanceException;
import bank.exceptions.InvalidAmountException;
import bank.interfaces.Printable;

/**
 * One bank account.
 *
 * [Unit 2.6] ABSTRACT CLASS: you can NOT write "new Account(...)".
 *            You create a SavingsAccount, StudentAccount or CurrentAccount instead.
 * [Unit 3.5] It IMPLEMENTS the Printable interface, so it must have a summary() method.
 */
public abstract class Account implements Printable {

    // [Unit 1.6] STATIC member: ONE counter shared by ALL accounts (not one per object)
    private static int nextNumber = 1001;

    // [Unit 1.7] ENCAPSULATION: every field is private. Outside code can only use the methods below.
    // [Unit 1.2] VARIABLES: these are instance variables (each account has its own copy)
    private final int accountNumber;
    private final String ownerName;
    private final String pin;                          // the PIN never leaves this class
    private BigDecimal balance;                        // BigDecimal = exact money (double is NOT exact)

    // [Unit 2.7] COMPOSITION: the history list is created INSIDE the account and dies with it
    private final List<Transaction> history = new ArrayList<>();

    // [Unit 1.5] CONSTRUCTOR: same name as the class, no return type, runs on "new"
    // [Unit 3.4] CONSTRUCTOR CHAINING: this(...) calls the other constructor below
    protected Account(String ownerName, String pin) {
        this(ownerName, pin, BigDecimal.ZERO);
    }

    // [Unit 1.6] OVERLOADED constructor (same name, different parameters)
    // [Unit 3.2] PROTECTED: only child classes can call it (through super)
    protected Account(String ownerName, String pin, BigDecimal openingBalance) {
        this.accountNumber = nextNumber++;            // [Unit 1.6] "this" = the object being created
        this.ownerName = ownerName;                    // this.ownerName = field, ownerName = parameter
        this.pin = pin;
        this.balance = openingBalance;
    }

    // [Unit 2.6] ABSTRACT methods: no body here. Every child class MUST write its own version.
    public abstract String getType();
    public abstract BigDecimal getTransferLimit();

    /** Checks a PIN without ever showing the real one (encapsulation = security). */
    public boolean checkPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    // [Unit 1.6] METHOD OVERLOADING: two deposit() methods with different parameters
    public void deposit(BigDecimal amount) {
        deposit(amount, 0);
    }

    public void deposit(BigDecimal amount, int fromAccount) {
        checkPositive(amount);
        balance = balance.add(amount);
        history.add(new Transaction(fromAccount == 0 ? "DEPOSIT" : "RECEIVED", amount, fromAccount));
    }

    // [Unit 2.4] FINAL METHOD: child classes can NOT override it and skip these checks
    // [Unit 4.3] "throws" DECLARES that this method may throw a checked exception
    public final void withdraw(BigDecimal amount, int toAccount) throws InsufficientBalanceException {
        checkPositive(amount);

        // [Unit 2.2] DYNAMIC METHOD DISPATCH: Java runs getTransferLimit() of the REAL object
        //            (Savings, Student or Current) even though this code is in Account.
        if (amount.compareTo(getTransferLimit()) > 0) {
            throw new InvalidAmountException(getType() + " accounts can send at most Rs." + getTransferLimit());
        }
        if (balance.compareTo(amount) < 0) {           // [Unit 1.3] relational check with compareTo
            throw new InsufficientBalanceException(balance, amount);   // [Unit 4.3] "throw" actually throws
        }
        balance = balance.subtract(amount);
        history.add(new Transaction("SENT", amount, toAccount));
    }

    private static void checkPositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException("Amount must be more than zero");
        }
    }

    // ---------- getters: read-only access (there is NO setBalance) ----------
    public int getAccountNumber() { return accountNumber; }
    public String getOwnerName()  { return ownerName; }
    public BigDecimal getBalance() { return balance; }
    public List<Transaction> getHistory() { return List.copyOf(history); }  // a copy, so nobody can edit it
    public static int getTotalAccounts() { return nextNumber - 1001; }      // static method

    // [Unit 3.5] the method the Printable interface asked for
    @Override
    public String summary() {
        return accountNumber + " | " + ownerName + " | " + getType() + " | Rs." + balance;
    }

    // [Unit 2.5] OBJECT CLASS: every class extends Object. We override 3 of its methods.
    @Override
    public String toString() {
        return summary();
    }

    @Override
    public boolean equals(Object other) {             // two accounts are equal if the number matches
        if (this == other) {
            return true;
        }
        if (!(other instanceof Account)) {
            return false;
        }
        Account that = (Account) other;                // [Unit 2.2] downcasting
        return this.accountNumber == that.accountNumber;
    }

    @Override
    public int hashCode() {                           // rule: override equals() -> override hashCode()
        return Integer.hashCode(accountNumber);
    }

    // [Unit 1.5] DESTRUCTOR? Java has none. The Garbage Collector deletes objects nobody uses.
    // finalize() was the old "cleanup" method, but it is DEPRECATED because it may never run.
    // We close files with try-with-resources instead (see FileManager.java).
}
