package bank;                                         // [Unit 1.2] PROGRAM STRUCTURE: 1. package

import java.io.File;                                  //                                2. imports
import java.math.BigDecimal;
import java.util.Scanner;

import bank.exceptions.AccountNotFoundException;
import bank.exceptions.InsufficientBalanceException;
import bank.exceptions.InvalidAmountException;
import bank.model.Account;
import bank.model.Transaction;
import bank.service.Bank;
import bank.util.FileManager;

/**
 * SecureBank, student version. A console bank where users open accounts and send money.
 *
 * [Unit 1.2] HOW IT RUNS:  javac turns these .java files into .class BYTECODE,
 *            and the JVM runs that bytecode on any OS (Windows, Linux, Mac).
 *            JDK = tools to write Java (javac) · JRE = what runs it · JVM = the engine inside the JRE.
 *
 * Run:  run.bat         (interactive menu)
 *       run.bat demo    (plays every case automatically, good for presenting)
 */
public class Main {                                   //                                3. class

    // [Unit 1.6] STATIC field: one Scanner shared by the whole program
    private static final Scanner input = new Scanner(System.in);

    // [Unit 1.6] STATIC BLOCK: runs ONCE, when the JVM loads this class, before main()
    static {
        System.out.println("Loading SecureBank (student version)...");
    }

    // 4. main(): the entry point. static, so the JVM can call it without creating an object.
    public static void main(String[] args) {
        Bank bank = new Bank("SecureBank", new FileManager("transactions.txt"));

        if (args.length > 0 && args[0].equals("demo")) {   // [Unit 1.3] logical operator &&
            runDemo(bank);
            return;
        }

        boolean running = true;                        // [Unit 1.2] boolean variable
        do {                                           // [Unit 1.3] DO-WHILE: the menu shows at least once
            printMenu();
            String choice = input.nextLine().trim();
            try {
                switch (choice) {                      // [Unit 1.3] SWITCH
                    case "1": openAccount(bank); break;
                    case "2": deposit(bank); break;
                    case "3": transfer(bank); break;
                    case "4": bank.printAllAccounts(); break;
                    case "5": showHistory(bank); break;
                    case "6": bank.printInterest(); break;
                    case "7": showSavedFile(bank); break;
                    case "0": running = false; break;
                    default: System.out.println("  Please type a number from the menu.");
                }
            } catch (AccountNotFoundException | InsufficientBalanceException e) {  // [Unit 4.2] multi-catch
                System.out.println("  Error: " + e.getMessage());
            } catch (NumberFormatException e) {       // [Unit 4.4] BUILT-IN exception: "abc" is not a number
                System.out.println("  Error: please type a valid number.");
            } catch (InvalidAmountException | SecurityException e) {
                System.out.println("  Error: " + e.getMessage());
            } finally {                                // [Unit 4.4] finally runs after every menu choice
                System.out.println();
            }
        } while (running);

        bank.backupLog();
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("===== SecureBank =====");
        System.out.println("1. Open account      2. Deposit         3. Send money");
        System.out.println("4. All accounts      5. My history      6. Interest");
        System.out.println("7. Saved file        0. Exit");
        System.out.print("Choose: ");
    }

    // ---------------- menu actions ----------------

    private static void openAccount(Bank bank) {
        String name = ask("Your name: ");
        String pin = ask("Choose a 4-digit PIN: ");
        String type = ask("Type (SAVINGS / STUDENT / CURRENT): ");
        Account account = bank.openAccount(name, pin, type);
        System.out.println("  Opened! Your account number is " + account.getAccountNumber()
                + " and you got Rs." + Bank.WELCOME_BONUS + " welcome money.");
    }

    private static void deposit(Bank bank) throws AccountNotFoundException {
        int number = Integer.parseInt(ask("Account number: "));        // may throw NumberFormatException
        BigDecimal amount = new BigDecimal(ask("Amount: "));
        Account account = bank.find(number);
        account.deposit(amount);
        System.out.println("  New balance: Rs." + account.getBalance());
    }

    private static void transfer(Bank bank) throws AccountNotFoundException, InsufficientBalanceException {
        int from = Integer.parseInt(ask("Your account number: "));
        String pin = ask("Your PIN: ");
        int to = Integer.parseInt(ask("Send to account number: "));
        BigDecimal amount = new BigDecimal(ask("Amount: "));
        bank.transfer(from, pin, to, amount);
        System.out.println("  Sent Rs." + amount + " to " + to + ". New balance: Rs." + bank.find(from).getBalance());
    }

    private static void showHistory(Bank bank) throws AccountNotFoundException {
        Account account = bank.find(Integer.parseInt(ask("Account number: ")));
        for (Transaction t : account.getHistory()) {   // [Unit 1.3] for-each loop
            System.out.println("  " + t);
        }
    }

    private static void showSavedFile(Bank bank) {
        for (String line : bank.savedLog()) {
            System.out.println("  " + line);
        }
    }

    private static String ask(String question) {
        System.out.print("  " + question);
        return input.nextLine().trim();
    }

    // ---------------- demo mode: every case, no typing needed ----------------

    private static void runDemo(Bank bank) {
        new File("transactions.txt").delete();        // start the demo with an empty file

        step("1. Why banks use BigDecimal, not double");
        double wrong = 0.1 + 0.2;                      // [Unit 1.2] DATA TYPE double: binary, not exact
        BigDecimal right = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println("  double:     0.1 + 0.2 = " + wrong);
        System.out.println("  BigDecimal: 0.1 + 0.2 = " + right);

        step("2. Open three accounts (a for loop over arrays)");
        String[] names = {"Asha", "Ravi", "ShopKart"};
        String[] types = {"STUDENT", "SAVINGS", "CURRENT"};
        Account[] opened = new Account[names.length];
        for (int i = 0; i < names.length; i++) {       // [Unit 1.3] FOR loop, ++ operator
            opened[i] = bank.openAccount(names[i], "1111", types[i]);
        }
        int asha = opened[0].getAccountNumber();
        int ravi = opened[1].getAccountNumber();
        int shop = opened[2].getAccountNumber();
        bank.printAllAccounts();

        step("3. Transfers: one works, the rest are stopped by the rules");
        tryTransfer(bank, asha, "1111", ravi, "300");    // OK
        tryTransfer(bank, asha, "1111", ravi, "1500");   // over the STUDENT limit (dynamic dispatch)
        tryTransfer(bank, ravi, "1111", asha, "4000");   // not enough money
        tryTransfer(bank, ravi, "9999", asha, "10");     // wrong PIN
        tryTransfer(bank, ravi, "1111", 5555, "10");     // no such account
        tryTransfer(bank, ravi, "1111", asha, "-50");    // negative amount
        tryTransfer(bank, ravi, "1111", asha, "abc");    // not a number

        step("4. A big business transfer pays a Rs.5 fee (lambda FeeRule)");
        opened[2].deposit(new BigDecimal("10000"));
        tryTransfer(bank, shop, "1111", ravi, "2500");
        bank.printAllAccounts();

        step("5. Asha's history (composition: the account owns its list)");
        for (Transaction t : opened[0].getHistory()) {
            System.out.println("  " + t);
        }

        step("6. Interest (interfaces + instanceof)");
        bank.printInterest();

        step("7. Read the saved file back (character stream), then back it up (byte stream)");
        for (String line : bank.savedLog()) {
            System.out.println("  " + line);
        }
        bank.backupLog();
    }

    /** Tries one transfer and prints what happened. */
    private static void tryTransfer(Bank bank, int from, String pin, int to, String amountText) {
        System.out.print("  " + from + " -> " + to + "  Rs." + amountText + " : ");
        try {
            BigDecimal amount = new BigDecimal(amountText);    // "abc" -> NumberFormatException
            bank.transfer(from, pin, to, amount);
            System.out.println("OK");
        } catch (InsufficientBalanceException e) {            // our CHECKED exception
            System.out.println("REFUSED - " + e.getMessage());
        } catch (AccountNotFoundException e) {
            System.out.println("REFUSED - " + e.getMessage());
        } catch (InvalidAmountException | SecurityException e) {
            System.out.println("REFUSED - " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("REFUSED - '" + amountText + "' is not a number");
        }
    }

    private static void step(String title) {
        System.out.println();
        System.out.println(">> " + title);
    }
}
