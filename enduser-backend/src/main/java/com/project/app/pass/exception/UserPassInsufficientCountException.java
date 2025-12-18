package com.project.app.pass.exception;

public class UserPassInsufficientCountException extends RuntimeException{
    public UserPassInsufficientCountException() {
        super("잔여 횟수가 없습니다.");
    }
}
