package org.delcom.ifs25004springbootcashflow.adapter.presenter;

import org.delcom.ifs25004springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinancePresenterTest {
    final FinancePresenter p = new FinancePresenter();
    final Transaction t = new Transaction(7, 1, "Gaji", 1_000_000, TransactionType.INCOME, null,
            LocalDateTime.of(2026, 3, 4, 9, 5));

    @Test
    void money() {
        assertEquals("Rp 1,000,000.00", p.formatMoney(1_000_000));
        assertEquals("Rp 0.00", p.formatMoney(0));
        assertEquals("Saldo: Rp 4,975,000.00", p.formatBalance(4_975_000));
    }

    @Test
    void lines() {
        assertEquals("[7] Gaji | Rp 1,000,000.00 | [Pemasukan]", p.formatTransaction(t));
        assertEquals("Pengeluaran", p.typeLabel(TransactionType.EXPENSE));
    }

    @Test
    void datesAndMessages() {
        assertEquals("04/03/2026 09:05", p.formatDate(t.getCreatedAt()));
        assertEquals("-", p.formatDate(null));
        assertEquals("Pemasukan Rp 1,000,000.00 berhasil dicatat", p.addedMessage(t));
        assertEquals("Transaksi #7 berhasil dihapus", p.deletedMessage(7));
        assertEquals("2 transaksi hasil AI berhasil ditambahkan", p.savedAiMessage(2));
    }
}
