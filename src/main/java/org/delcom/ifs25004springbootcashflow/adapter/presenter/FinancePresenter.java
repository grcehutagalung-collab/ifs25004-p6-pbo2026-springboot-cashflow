package org.delcom.ifs25004springbootcashflow.adapter.presenter;

import org.delcom.ifs25004springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25004springbootcashflow.domain.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format teks/uang untuk tampilan; bukan tanggung jawab entity. */
public class FinancePresenter {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Contoh: Rp 1,000,000.00 */
    public String formatMoney(long amount) {
        return "Rp " + String.format(Locale.US, "%,.2f", BigDecimal.valueOf(amount));
    }

    public String formatTransaction(Transaction t) {
        return "[" + t.getId() + "] " + t.getDescription() + " | " + formatMoney(t.getAmount())
                + " | [" + typeLabel(t.getType()) + "]";
    }

    public String formatBalance(long balance) {
        return "Saldo: " + formatMoney(balance);
    }

    public String typeLabel(TransactionType type) {
        return type.label();
    }

    public String formatDate(LocalDateTime time) {
        return time == null ? "-" : DATE.format(time);
    }

    public String addedMessage(Transaction t) {
        return typeLabel(t.getType()) + " " + formatMoney(t.getAmount()) + " berhasil dicatat";
    }

    public String deletedMessage(int id) {
        return "Transaksi #" + id + " berhasil dihapus";
    }

    public String savedAiMessage(int count) {
        return count + " transaksi hasil AI berhasil ditambahkan";
    }
}
