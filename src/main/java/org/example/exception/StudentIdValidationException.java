package org.example.exception;

public class StudentIdValidationException extends StudentValidationException {
    public StudentIdValidationException(String message) {
        super(message);
    }
}