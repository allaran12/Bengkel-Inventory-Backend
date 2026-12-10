package com.bengkel.inventory.exception;

public class DuplicateDataException extends BusinessException {

    public DuplicateDataException(String message) {
        super(ErrorCode.DUPLICATE_DATA, message);
    }
}
