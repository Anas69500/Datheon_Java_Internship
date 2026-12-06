/** Thrown when a PIN fails verification or a new PIN does not meet policy. */
public class InvalidPINException extends Exception {
    public InvalidPINException(String message) {
        super(message);
    }
}
