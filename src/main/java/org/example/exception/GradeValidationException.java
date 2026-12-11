package org.example.exception;

public class GradeValidationException extends RuntimeException {
    public GradeValidationException(String message) {
        super(message);
    }
}