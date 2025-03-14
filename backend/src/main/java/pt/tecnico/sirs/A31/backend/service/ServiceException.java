package pt.tecnico.sirs.A31.backend.service;

public class ServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private Code code;

    public enum Code {
        OK,
        NO_SESSION_PENDING,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED,
        GROUP_NOT_FOUND,
        WRONG_SEQUENCE_NUMBER,
        USER_ALREADY_EXISTS,
        GROUP_ALREADY_EXISTS,
        USER_DOES_NOT_BELONG_TO_GROUP,
        GROUP_HAS_NO_KEY,
        USER_ALREADY_BELONGS_TO_GROUP,
    }
    
    public ServiceException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code getCode() {
        return code;
    }
    
}
