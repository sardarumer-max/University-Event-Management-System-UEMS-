package service;

/**
 * Simple value object returned by service methods so UI classes can display
 * outcomes without containing business logic or printing to System.out.
 */
public class OperationResult {

    private boolean success;
    private String message;

    public OperationResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
}
