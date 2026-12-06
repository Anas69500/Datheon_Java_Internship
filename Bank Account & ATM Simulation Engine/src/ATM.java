import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ATM {
    private final Map<String, Customer> customerDatabase;
    private final Scanner scanner;

    public ATM() {
        this.customerDatabase = new HashMap<>();
        this.scanner = new Scanner(System.in);
        seedSampleCustomers();
    }

    private void seedSampleCustomers() {
        Customer c1 = new Customer("CUST101", "Aarav Sharma", "1234");
        c1.addAccount(new SavingsAccount("SAV-1001", 25000.00, 4.5));
        c1.addAccount(new CheckingAccount("CHK-1001", 10000.00, 5000.00));

        Customer c2 = new Customer("CUST102", "Diya Patel", "5678");
        c2.addAccount(new SavingsAccount("SAV-2001", 50000.00, 5.0));
        c2.addAccount(new CheckingAccount("CHK-2001", 15000.00, 3000.00));

        customerDatabase.put(c1.getCustomerId(), c1);
        customerDatabase.put(c2.getCustomerId(), c2);
    }

    public static void main(String[] args) {
        ATM atm = new ATM();
        atm.start();
    }

    public void start() {
        System.out.println("==========================================");
        System.out.println("       CORE BANKING ATM SIMULATION        ");
        System.out.println("==========================================");
        System.out.println("Sample Logins -> ID: CUST101 | PIN: 1234");
        System.out.println("                 ID: CUST102 | PIN: 5678");

        while (true) {
            System.out.print("\nEnter Customer ID (or 'EXIT' to quit): ");
            String custId = scanner.nextLine().trim().toUpperCase();

            if (custId.equals("EXIT")) {
                System.out.println("Thank you for using Core Banking ATM. Goodbye!");
                break;
            }

            Customer customer = customerDatabase.get(custId);
            if (customer == null) {
                System.out.println("Error: Customer ID not found.");
                continue;
            }

            try {
                authenticateCustomer(customer);
                runCustomerSession(customer);
            } catch (InvalidPINException e) {
                System.out.println("SECURITY ALERT: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private void authenticateCustomer(Customer customer) throws InvalidPINException {
        int attempts = 0;
        final int maxAttempts = 3;

        while (attempts < maxAttempts) {
            System.out.print("Enter 4-Digit PIN: ");
            String enteredPin = scanner.nextLine();
            try {
                customer.verifyPin(enteredPin);
                System.out.println("Welcome, " + customer.getName() + "!");
                return;
            } catch (InvalidPINException e) {
                attempts++;
                int remaining = maxAttempts - attempts;
                if (remaining > 0) {
                    System.out.println(e.getMessage() + " Attempts remaining: " + remaining);
                } else {
                    throw new InvalidPINException("Card temporarily locked after 3 failed PIN attempts.");
                }
            }
        }
    }

    private void runCustomerSession(Customer customer) {
        Account activeAccount = selectAccount(customer);
        if (activeAccount == null) return;

        boolean sessionActive = true;
        while (sessionActive) {
            System.out.println("\n------------------------------------------");
            System.out.printf("Active: %s (%s) | Balance: %.2f%n",
                    activeAccount.getAccountType(), activeAccount.getAccountNumber(), activeAccount.getBalance());
            System.out.println("------------------------------------------");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Funds");
            System.out.println("3. Withdraw Funds");
            System.out.println("4. Apply Monthly Interest (Savings Only)");
            System.out.println("5. View Transaction Audit Trail");
            System.out.println("6. Switch Account");
            System.out.println("7. Logout");

            int choice = readInt("Select an option (1-7): ");
            switch (choice) {
                case 1 -> {
                    System.out.printf("Current Balance: %.2f%n", activeAccount.getBalance());
                    if (activeAccount instanceof CheckingAccount chk) {
                        System.out.printf("Overdraft Limit: %.2f (Total Available: %.2f)%n",
                                chk.getOverdraftLimit(), chk.getBalance() + chk.getOverdraftLimit());
                    }
                }
                case 2 -> handleDeposit(activeAccount);
                case 3 -> handleWithdrawal(activeAccount);
                case 4 -> handleInterest(activeAccount);
                case 5 -> activeAccount.printStatement();
                case 6 -> {
                    Account switched = selectAccount(customer);
                    if (switched != null) activeAccount = switched;
                }
                case 7 -> {
                    System.out.println("Logged out safely.");
                    sessionActive = false;
                }
                default -> System.out.println("Invalid selection. Choose 1-7.");
            }
        }
    }

    private Account selectAccount(Customer customer) {
        List<Account> accounts = customer.getAccounts();
        System.out.println("\nSelect an Account:");
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            System.out.printf("%d. %s (%s) - Balance: %.2f%n",
                    i + 1, acc.getAccountType(), acc.getAccountNumber(), acc.getBalance());
        }
        int choice = readInt("Enter choice: ");
        if (choice < 1 || choice > accounts.size()) {
            System.out.println("Invalid account selection.");
            return null;
        }
        return accounts.get(choice - 1);
    }

    private void handleDeposit(Account account) {
        double amount = readDouble("Enter deposit amount: ");
        try {
            account.deposit(amount);
            System.out.printf("Success: Deposited %.2f. New Balance: %.2f%n", amount, account.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Transaction Declined: " + e.getMessage());
        }
    }

    private void handleWithdrawal(Account account) {
        double amount = readDouble("Enter withdrawal amount: ");
        try {
            account.withdraw(amount);
            System.out.printf("Success: Withdrew %.2f. New Balance: %.2f%n", amount, account.getBalance());
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("Transaction Declined: " + e.getMessage());
        }
    }

    private void handleInterest(Account account) {
        if (account instanceof SavingsAccount savings) {
            double credited = savings.applyMonthlyInterest();
            System.out.printf("Success: Credited monthly interest of %.2f. New Balance: %.2f%n",
                    credited, savings.getBalance());
        } else {
            System.out.println("Operation Not Supported: Interest calculation applies only to Savings Accounts.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid numeric amount.");
            }
        }
    }
}
