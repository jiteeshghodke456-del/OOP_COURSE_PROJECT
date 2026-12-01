package bank.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import bank.exceptions.AccountNotFoundException;
import bank.exceptions.InsufficientBalanceException;
import bank.exceptions.InvalidAmountException;
import bank.interfaces.FeeRule;
import bank.interfaces.InterestBearing;
import bank.interfaces.KycVerified;
import bank.interfaces.Printable;
import bank.model.Account;
import bank.model.CurrentAccount;
import bank.model.SavingsAccount;
import bank.model.StudentAccount;
import bank.util.FileManager;

/**
 * The bank: keeps all accounts and moves money between them.
 */
public class Bank {

    public static final BigDecimal WELCOME_BONUS = new BigDecimal("1000");

    private final String name;

    // [Unit 2.7] AGGREGATION: the bank HAS accounts, but an account is a separate object.
    //            (A Map stores each account under its number, so we can find it quickly.)
    private final Map<Integer, Account> accounts = new LinkedHashMap<>();

    // [Unit 2.7] AGGREGATION again: the FileManager is created outside (in Main) and passed in
    private final FileManager file;

    // [Unit 3.6] a FUNCTIONAL interface written as a LAMBDA:
    //            transfers up to Rs.2000 are free, bigger ones cost Rs.5
    private final FeeRule feeRule = amount -> amount.compareTo(new BigDecimal("2000")) > 0
            ? new BigDecimal("5") : BigDecimal.ZERO;

    public Bank(String name, FileManager file) {
        this.name = name;
        this.file = file;
    }

    // [Unit 1.6] METHOD OVERLOADING: openAccount with 2 or with 3 parameters
    public Account openAccount(String owner, String pin) {
        return openAccount(owner, pin, "SAVINGS");
    }

    public Account openAccount(String owner, String pin, String type) {
        Account account;                               // [Unit 2.2] parent-type variable (upcasting)
        switch (type.toUpperCase()) {                  // [Unit 1.3] SWITCH
            case "STUDENT":
                account = new StudentAccount(owner, pin);
                break;
            case "CURRENT":
                account = new CurrentAccount(owner, pin, BigDecimal.ZERO);
                break;
            default:
                account = new SavingsAccount(owner, pin);
        }
        account.deposit(WELCOME_BONUS);
        accounts.put(account.getAccountNumber(), account);
        file.save("OPEN     | " + account.summary());
        return account;
    }

    /** Finds an account or throws a CHECKED exception the caller must handle. */
    public Account find(int number) throws AccountNotFoundException {
        Account account = accounts.get(number);
        if (account == null) {
            throw new AccountNotFoundException(number);
        }
        return account;
    }

    /**
     * Moves money. Order matters for safety:
     * the money is taken FIRST (this throws if anything is wrong), and only then given.
     * So a transfer can never stop halfway with money lost.
     */
    public void transfer(int fromNumber, String pin, int toNumber, BigDecimal amount)
            throws AccountNotFoundException, InsufficientBalanceException {
        Account from = find(fromNumber);
        if (!from.checkPin(pin)) {
            throw new SecurityException("Wrong PIN");  // [Unit 4.4] a BUILT-IN Java exception
        }
        Account to = find(toNumber);
        if (from.equals(to)) {                         // [Unit 2.5] equals() from the Object class
            throw new InvalidAmountException("You cannot send money to yourself");
        }
        BigDecimal fee = feeRule.feeFor(amount);
        from.withdraw(amount.add(fee), toNumber);     // throws if over limit or not enough money
        to.deposit(amount, fromNumber);
        file.save("TRANSFER | " + fromNumber + " -> " + toNumber + " | Rs." + amount + " | fee Rs." + fee);
    }

    /** [Unit 2.2] DYNAMIC METHOD DISPATCH: one loop, but each account prints its OWN type. */
    public void printAllAccounts() {
        System.out.println(Printable.line());
        System.out.println("  " + name + " - " + Account.getTotalAccounts() + " account(s)");
        System.out.println(Printable.line());
        for (Account account : accounts.values()) {   // [Unit 1.3] for-each loop
            account.print();                           // default method from the Printable interface
        }
    }

    public void printInterest() {
        for (Account account : accounts.values()) {
            // instanceof checks which interfaces an object has
            if (account instanceof InterestBearing) {
                InterestBearing saver = (InterestBearing) account;
                System.out.println("  " + account.getOwnerName() + " earns Rs."
                        + saver.yearlyInterestOn(account.getBalance()) + " per year");
            }
            if (account instanceof KycVerified) {      // marker interface check
                System.out.println("  " + account.getOwnerName() + " is a KYC-verified business account");
            }
        }
    }

    public List<String> savedLog() {
        return file.readAll();
    }

    public void backupLog() {
        file.backup();
    }
}
