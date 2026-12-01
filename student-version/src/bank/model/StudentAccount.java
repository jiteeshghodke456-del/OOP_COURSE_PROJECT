package bank.model;

import java.math.BigDecimal;

/**
 * A savings account for students: smaller limit, a little more interest.
 *
 * [Unit 2.1] MULTILEVEL INHERITANCE: Account -> SavingsAccount -> StudentAccount
 * [Unit 2.4] FINAL CLASS: nobody can extend StudentAccount any further.
 */
public final class StudentAccount extends SavingsAccount {

    public StudentAccount(String ownerName, String pin) {
        super(ownerName, pin);                         // goes up to SavingsAccount, then to Account
    }

    @Override
    public String getType() {
        return "STUDENT";
    }

    @Override
    public BigDecimal getTransferLimit() {
        return new BigDecimal("1000");
    }

    // [Unit 2.3] super.method() reuses the PARENT's version and adds 1% on top
    @Override
    public BigDecimal getInterestRate() {
        return super.getInterestRate().add(new BigDecimal("0.01"));
    }
}
