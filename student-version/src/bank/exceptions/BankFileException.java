package bank.exceptions;

/**
 * [Unit 4.6] CHAINED EXCEPTION.
 * When a file error (IOException) happens, we wrap it inside this exception.
 * The original error is kept as the "cause" and can be read back with getCause().
 */
public class BankFileException extends RuntimeException {

    public BankFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
