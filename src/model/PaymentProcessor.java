package model;

/**
 * Abstract payment processor contract (DIP).
 * High-level classes (Payment, RegistrationService) depend on this interface
 * rather than a concrete gateway implementation.
 */
public interface PaymentProcessor {

    String charge(double amount, String ref, double walletBalance);

    boolean refund(String txnRef);

    String getStatus(String txnRef);
}
