package org.example.academicservice.exception;



public class ExamScheduleNotFoundException extends RuntimeException {
    public ExamScheduleNotFoundException(String message) {
        super(message);
    }
}
