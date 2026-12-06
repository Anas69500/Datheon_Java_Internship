public class CheckingAccount extends Account {
    private final double overdraftLimit;

    public CheckingAccount(String accountNumber, double initialBalance, double overdraftLimit) {
        super(accountNumber, initialBalance);
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        double maxAvailable = balance + overdraftLimit;
        if (amount > maxAvailable) {
            throw new InsufficientFundsException(
                    String.format("Overdraft limit exceeded. Max available (incl. %.2f overdraft): %.2f, Requested: %.2f",
                            overdraftLimit, maxAvailable, amount));
        }
        balance -= amount;
        recordTransaction(balance < 0 ? "OVERDRAFT_WD" : "WITHDRAWAL", amount);
    }

    @Override
    public String getAccountType() {
        return "Checking Account";
    }
}
