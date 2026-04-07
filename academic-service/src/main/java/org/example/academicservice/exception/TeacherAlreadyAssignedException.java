package org.example.academicservice.exception;

public class TeacherAlreadyAssignedException extends RuntimeException {
    public TeacherAlreadyAssignedException(String message) {
        super(message);
    }
}