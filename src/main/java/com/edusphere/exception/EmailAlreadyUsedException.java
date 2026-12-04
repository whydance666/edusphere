package com.edusphere.exception;

public class EmailAlreadyUsedException extends BusinessException {
    public EmailAlreadyUsedException() { super("Пользователь с таким email уже зарегистрирован"); }
}
