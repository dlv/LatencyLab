package com.pradolabs.latencylab.exception;

public class UserNotFoundException extends RuntimeException {

    private final Long userId;

    public UserNotFoundException(Long userId) {
        super(userId == null
                ? "Usuário não encontrado."
                : "Usuário %d não encontrado.".formatted(userId));
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }
}
