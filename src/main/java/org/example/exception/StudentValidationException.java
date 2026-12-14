package org.example.exception;

public class StudentValidationException extends RuntimeException {

    public StudentValidationException(String message) {
        super(message);
    }
}
