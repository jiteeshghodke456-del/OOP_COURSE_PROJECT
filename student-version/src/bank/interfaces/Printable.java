package bank.interfaces;

/**
 * [Unit 3.5] INTERFACE = a contract. Any class that "implements Printable" MUST have summary().
 *
 * [Unit 3.6] FEATURES of interfaces shown here:
 *   - abstract method   -> summary()   (no body, the class writes it)
 *   - default method    -> print()     (has a body, classes get it for free)
 *   - static method     -> line()      (called as Printable.line())
 *   - constant          -> CURRENCY    (interface fields are always public static final)
 */
public interface Printable {

    String CURRENCY = "Rs.";

    String summary();

    default void print() {
        System.out.println("  " + summary());
    }

    static String line() {
        return "-".repeat(55);
    }
}
