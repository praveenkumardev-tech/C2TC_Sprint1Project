package com.tnsif.sprint1ptoject.exception;

public class CustomerAlreadyExistsException extends RuntimeException {
    
    public CustomerAlreadyExistsException(String message) {
        super(message);
    }
    
    public CustomerAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public CustomerAlreadyExistsException(String field, String value) {
        super("Customer already exists with " + field + ": " + value);
    }
}
