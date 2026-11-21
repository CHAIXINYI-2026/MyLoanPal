package myloanpal;

/**
 * Thrown when the user enters invalid data such as a negative amount or a bad date.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
