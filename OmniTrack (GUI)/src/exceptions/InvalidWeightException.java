package exceptions;

// ============================================================
// CONCEPT: CUSTOM EXCEPTION HANDLING
// Java allows us to create our OWN exception types by extending
// the built-in Exception class. This is called a "Custom Exception."
//
// WHY DO THIS? Instead of crashing with a vague error, we can
// throw a meaningful, business-specific exception like
// "InvalidWeightException" that tells exactly what went wrong.
//
// By extending Exception (not RuntimeException), we make this a
// "Checked Exception" — the compiler FORCES the caller to handle it.
// ============================================================
public class InvalidWeightException extends Exception {

    // CONCEPT: SERIALIZABLE / SERIALVERSIONUID
    // This is required when a class might be serialized.
    // It's a unique ID for the class version. Best practice to include it.
    private static final long serialVersionUID = 1L;

    // CONCEPT: CONSTRUCTOR CHAINING with super()
    // We call the parent class (Exception) constructor and pass our
    // custom error message. This message is what gets printed when
    // someone calls e.getMessage() on this exception.
    public InvalidWeightException(String message) {
        super(message);
    }
}
