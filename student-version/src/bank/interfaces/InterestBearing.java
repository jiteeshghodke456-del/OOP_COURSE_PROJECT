package bank.interfaces;

import java.math.BigDecimal;

/**
 * Accounts that earn interest.
 *
 * [Unit 3.7] INTERFACE INHERITANCE: InterestBearing EXTENDS Printable,
 *            so a class implementing it must also write summary().
 */
public interface InterestBearing extends Printable {

    BigDecimal getInterestRate();                      // e.g. 0.04 = 4% per year

    /** Default method: interest for one year on the given amount. */
    default BigDecimal yearlyInterestOn(BigDecimal amount) {
        return amount.multiply(getInterestRate());
    }
}
