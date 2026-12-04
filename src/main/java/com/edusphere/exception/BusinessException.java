package com.edusphere.exception;

/** Нарушение бизнес-правила. Сообщение предназначено для показа пользователю. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
