package bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One line of an account's history.
 *
 * [Unit 2.4] FINAL CLASS + final fields = IMMUTABLE: once created, it can never change.
 *            A bank's history must not be edited later.
 * [Unit 2.6] ASSOCIATION: it only REMEMBERS the other account's number. It does not own that account.
 */
public final class Transaction {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd-MM HH:mm:ss");

    private final String type;
    private final BigDecimal amount;
    private final int otherAccount;                    // 0 = no other account (a plain deposit)
    private final LocalDateTime time;

    public Transaction(String type, BigDecimal amount, int otherAccount) {
        this.type = type;
        this.amount = amount;
        this.otherAccount = otherAccount;
        this.time = LocalDateTime.now();
    }

    @Override
    public String toString() {
        String other = (otherAccount == 0) ? "" : "  (account " + otherAccount + ")";   // [Unit 1.3] ternary operator
        return time.format(TIME) + "  " + type + "  Rs." + amount + other;
    }
}
