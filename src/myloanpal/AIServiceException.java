package myloanpal;

/**
 * Thrown when the AI service cannot be reached or the API key is missing.
 */
public class AIServiceException extends Exception {
    public AIServiceException(String message) {
        super(message);
    }

    public AIServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}