package org.delcom.ifs18000springbootcashflow.domain.entity;

public enum TransactionType {
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Pemasukan bernilai positif, pengeluaran negatif (untuk perhitungan saldo). */
    public long signed(long amount) {
        return this == INCOME ? amount : -amount;
    }
}
