package com.ved.exception;

/**
 * Thrown when a word has invalid data (empty, too long, wrong characters...).
 */
public class WordValidationException extends Exception {

    public WordValidationException(String message) {
        super(message);
    }
}
