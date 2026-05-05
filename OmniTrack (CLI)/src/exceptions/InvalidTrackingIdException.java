package exceptions;


public class InvalidTrackingIdException extends Exception {

    private static final long serialVersionUID = 2L;

    public InvalidTrackingIdException(String message) {
        super(message);
    }
}
