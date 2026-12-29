package com.store.catalog.error;

public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(Throwable cause) {
        super("FakeStore API could not be reached", cause);
    }
}
