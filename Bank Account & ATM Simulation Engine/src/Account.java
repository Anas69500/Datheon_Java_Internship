import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Account {
    private final String accountNumber;
    protected double balance;
    private final List<TransactionLog> transactionHistory;

    public Account(String accountNumber, double initialBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.accountNumber = accountNumber.trim();
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        recordTransaction("OPENING_BALANCE", initialBalance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public List<TransactionLog> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    protected void recordTransaction(String type, double amount) {
        transactionHistory.add(new TransactionLog(type, amount, this.balance));
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        recordTransaction("DEPOSIT", amount);
    }

    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public abstract String getAccountType();

    public void printStatement() {
        String divider = "+---------------------+--------------------+--------------+-----------------+";
        System.out.println("\nAccount Statement: " + getAccountType() + " (" + accountNumber + ")");
        System.out.println(divider);
        System.out.println(String.format("| %-19s | %-18s | %-12s | %-15s |",
                "Timestamp", "Transaction Type", "Amount", "Result Balance"));
        System.out.println(divider);
        for (TransactionLog log : transactionHistory) {
            System.out.println(log);
        }
        System.out.println(divider);
    }
}
