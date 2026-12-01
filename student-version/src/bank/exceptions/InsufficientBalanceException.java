package bank.exceptions;

import java.math.BigDecimal;

/**
 * [Unit 4.5] OUR OWN EXCEPTION.
 * It extends Exception, so it is a CHECKED exception:
 * the compiler forces callers to catch it or declare it with "throws".
 */
public class InsufficientBalanceException extends Exception {

    private final BigDecimal balance;                  // extra data a plain message can't carry
    private final BigDecimal requested;

    public InsufficientBalanceException(BigDecimal balance, BigDecimal requested) {
        super("Not enough money: you have Rs." + balance + " but need Rs." + requested);
        this.balance = balance;
        this.requested = requested;
    }

    public BigDecimal getBalance() { return balance; }
    public BigDecimal getRequested() { return requested; }
}
