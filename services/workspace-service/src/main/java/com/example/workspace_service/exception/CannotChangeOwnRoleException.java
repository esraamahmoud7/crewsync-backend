package com.example.workspace_service.exception;

public class CannotChangeOwnRoleException extends RuntimeException {
    public CannotChangeOwnRoleException(String message) {
        super(message);
    }
}
