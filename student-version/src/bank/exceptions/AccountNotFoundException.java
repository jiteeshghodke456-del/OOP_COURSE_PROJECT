package bank.exceptions;

/** [Unit 4.5] OUR OWN CHECKED EXCEPTION: thrown when an account number does not exist. */
public class AccountNotFoundException extends Exception {

    public AccountNotFoundException(int accountNumber) {
        super("No account with number " + accountNumber);
    }
}
