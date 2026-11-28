package labinventory;

public class DuplicateIdException extends Exception {
    private static final long serialVersionUID = 1L;
    public DuplicateIdException(String id) { super("Equipment ID already exists: " + id); }
}
