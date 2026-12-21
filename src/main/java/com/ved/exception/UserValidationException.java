package com.ved.exception;

/**
 * Thrown when a username or password is not valid, or a login fails.
 */
public class UserValidationException extends Exception {

    public UserValidationException(String message) {
        super(message);
    }
}
