import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransactionLog {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime timestamp;
    private final String type;
    private final double amount;
    private final double resultingBalance;

    public TransactionLog(String type, double amount, double resultingBalance) {
        this.timestamp = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.resultingBalance = resultingBalance;
    }

    @Override
    public String toString() {
        return String.format("| %-19s | %-18s | %12.2f | %15.2f |",
                timestamp.format(FORMATTER),
                type,
                amount,
                resultingBalance);
    }
}
