package bank.model;

import java.math.BigDecimal;

import bank.interfaces.KycVerified;

/**
 * A business account: big transfer limit, no interest.
 *
 * [Unit 2.1] HIERARCHICAL INHERITANCE: another child of Account (sibling of SavingsAccount).
 * [Unit 3.6] It implements a MARKER interface (KycVerified) that has no methods at all.
 */
public class CurrentAccount extends Account implements KycVerified {

    public CurrentAccount(String ownerName, String pin, BigDecimal openingBalance) {
        super(ownerName, pin, openingBalance);         // [Unit 2.3] calls the 3-parameter Account constructor
    }

    @Override
    public String getType() {
        return "CURRENT";
    }

    @Override
    public BigDecimal getTransferLimit() {
        return new BigDecimal("50000");
    }
}
