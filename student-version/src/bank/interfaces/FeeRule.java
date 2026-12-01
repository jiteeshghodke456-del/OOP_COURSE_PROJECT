package bank.interfaces;

import java.math.BigDecimal;

/**
 * [Unit 3.6] FUNCTIONAL INTERFACE: exactly ONE abstract method,
 *            so it can be written as a short LAMBDA, for example:
 *            FeeRule rule = amount -> BigDecimal.ZERO;
 */
@FunctionalInterface
public interface FeeRule {

    BigDecimal feeFor(BigDecimal amount);
}
