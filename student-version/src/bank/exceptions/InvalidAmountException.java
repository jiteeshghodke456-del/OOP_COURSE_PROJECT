package bank.exceptions;

/**
 * [Unit 4.5] OUR OWN EXCEPTION, but this one extends RuntimeException,
 * so it is UNCHECKED: methods may throw it without writing "throws".
 * Used for wrong input such as a negative amount.
 */
public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException(String message) {
        super(message);                                // super(...) passes the message to the parent class
    }
}
