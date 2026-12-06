public class SavingsAccount extends Account {
    private final double annualInterestRate; // e.g., 4.5 for 4.5%

    public SavingsAccount(String accountNumber, double initialBalance, double annualInterestRate) {
        super(accountNumber, initialBalance);
        if (annualInterestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        this.annualInterestRate = annualInterestRate;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (amount > balance) {
            throw new InsufficientFundsException(
                    String.format("Insufficient savings balance. Available: %.2f, Requested: %.2f", balance, amount));
        }
        balance -= amount;
        recordTransaction("WITHDRAWAL", amount);
    }

    public double applyMonthlyInterest() {
        double monthlyInterest = balance * (annualInterestRate / 100.0) / 12.0;
        balance += monthlyInterest;
        recordTransaction("INTEREST_CREDIT", monthlyInterest);
        return monthlyInterest;
    }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}
