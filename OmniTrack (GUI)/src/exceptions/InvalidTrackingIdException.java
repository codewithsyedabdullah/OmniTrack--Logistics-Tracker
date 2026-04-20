package exceptions;

// ============================================================
// CONCEPT: CUSTOM EXCEPTION HANDLING (Second Custom Exception)
// This exception is thrown when a user provides an invalid or
// unrecognized Tracking ID during a search operation.
//
// Having multiple specific exceptions makes error handling precise.
// You know EXACTLY what failed, not just that "something went wrong."
// ============================================================
public class InvalidTrackingIdException extends Exception {

    private static final long serialVersionUID = 2L;

    // CONCEPT: CONSTRUCTOR - Passing a message to the parent Exception class.
    public InvalidTrackingIdException(String message) {
        super(message);
    }
}
