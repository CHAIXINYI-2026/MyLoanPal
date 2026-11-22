package myloanpal;

/**
 * Thrown when the student tries to do something with a pet that is in recovery.
 * A pet with 0 health must rest and can only heal through on-time loan payments.
 */
public class PetInRecoveryException extends Exception {
    public PetInRecoveryException(String message) {
        super(message);
    }
}