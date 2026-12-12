package com.sportbook.presentation.common.security.controller;

import com.sportbook.common.security.InvalidRoleAssignmentException;
import com.sportbook.common.security.LastAdministratorException;
import com.sportbook.common.security.UserAccountNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = UserRoleManagementController.class)
public class UserRoleManagementControllerAdvice {

    @ExceptionHandler(UserAccountNotFoundException.class)
    public ResponseEntity<ProblemDetail> accountNotFound(UserAccountNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(InvalidRoleAssignmentException.class)
    public ResponseEntity<ProblemDetail> invalidRole(InvalidRoleAssignmentException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(LastAdministratorException.class)
    public ResponseEntity<ProblemDetail> lastAdministrator(LastAdministratorException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }
}
