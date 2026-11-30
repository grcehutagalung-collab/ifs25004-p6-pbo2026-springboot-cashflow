package org.delcom.ifs25004springbootcashflow.domain.exception;

/** Checked exception dasar untuk seluruh kegagalan domain. */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }
}
