package com.bankassure.api.models;

/** ParaBank expects the account type as a number when opening an account. */
public enum AccountType {
    CHECKING(0),
    SAVINGS(1);

    private final int code;

    AccountType(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }
}
