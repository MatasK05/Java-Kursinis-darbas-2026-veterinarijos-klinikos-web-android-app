package com.mkam.kursinis;

import java.io.IOException;

//server answered with an error code
public class ApiException extends IOException {
    private final int code;

    public ApiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
