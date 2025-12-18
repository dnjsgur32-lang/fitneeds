package com.project.app.pass.exception;

public class UserPassNotFoundException extends RuntimeException {

    public  UserPassNotFoundException() {
        super("이용권을 찾을 수 없습니다.");
    }
}
