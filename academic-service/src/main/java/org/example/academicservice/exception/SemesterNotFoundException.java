package org.example.academicservice.exception;

public class SemesterNotFoundException extends RuntimeException {
    public SemesterNotFoundException(String message) { super(message); }
}