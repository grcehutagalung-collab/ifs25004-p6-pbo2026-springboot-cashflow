package org.delcom.ifs18000springbootcashflow.usecase;

import org.delcom.ifs18000springbootcashflow.domain.exception.ValidationException;

/** Helper validasi input bisnis. */
final class Check {
    private Check() {
    }

    static String text(String value, String label) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(label + " tidak boleh kosong");
        }
        return value.trim();
    }

    static void id(int id) throws ValidationException {
        if (id <= 0) {
            throw new ValidationException("ID tidak valid");
        }
    }
}
