package com.example.secure.common.exception;

/** User-facing validation / domain failure (HTTP 400). */
public class UserInformException extends RuntimeException {

    public UserInformException(String message) {
        super(message);
    }
}
