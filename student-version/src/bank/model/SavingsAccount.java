package bank.model;

import java.math.BigDecimal;

import bank.interfaces.InterestBearing;

/**
 * A normal savings account.
 *
 * [Unit 2.1] HIERARCHICAL INHERITANCE: SavingsAccount and CurrentAccount both extend Account.
 * [Unit 3.5] A class can extend ONE class but implement MANY interfaces.
 */
public class SavingsAccount extends Account implements InterestBearing {

    private static final BigDecimal LIMIT = new BigDecimal("5000");   // static final = constant

    // [Unit 2.3] SUPER: super(...) calls the parent (Account) constructor. It must be the first line.
    public SavingsAccount(String ownerName, String pin) {
        super(ownerName, pin);
    }

    // [Unit 2.2] METHOD OVERRIDING: same name and parameters as in Account, new body
    @Override
    public String getType() {
        return "SAVINGS";
    }

    @Override
    public BigDecimal getTransferLimit() {
        return LIMIT;
    }

    // method from the InterestBearing interface
    @Override
    public BigDecimal getInterestRate() {
        return new BigDecimal("0.04");                // 4% per year
    }
}
