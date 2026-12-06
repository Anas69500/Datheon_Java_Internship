import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private final String customerId;
    private final String name;
    private final String pin;
    private final List<Account> accounts;

    public Customer(String customerId, String name, String pin) {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        }
        this.customerId = customerId;
        this.name = name;
        this.pin = pin;
        this.accounts = new ArrayList<>();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public void verifyPin(String enteredPin) throws InvalidPINException {
        if (enteredPin == null || !this.pin.equals(enteredPin.trim())) {
            throw new InvalidPINException("Authentication failed: Invalid 4-digit PIN.");
        }
    }
}
