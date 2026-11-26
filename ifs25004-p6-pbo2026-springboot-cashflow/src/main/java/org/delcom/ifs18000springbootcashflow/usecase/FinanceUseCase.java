package org.delcom.ifs18000springbootcashflow.usecase;

import org.delcom.ifs18000springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs18000springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs18000springbootcashflow.domain.repository.ITransactionRepository;

import java.util.List;

public class FinanceUseCase {
    /** Ringkasan keuangan seorang pengguna. */
    public record Summary(long count, long income, long expense) {
        public long balance() {
            return income - expense;
        }
    }

    private final ITransactionRepository transactions;

    public FinanceUseCase(ITransactionRepository transactions) {
        this.transactions = transactions;
    }

    public static long parseAmount(String text) throws ValidationException {
        String value = Check.text(text, "Jumlah");
        long amount;
        try {
            amount = Long.parseLong(value.replace(".", "").replace(",", ""));
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka");
        }
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih dari 0");
        }
        return amount;
    }

    public Transaction add(int userId, String description, String amountText, TransactionType type,
                           String proofPath) throws DomainException {
        return add(userId, description, parseAmount(amountText), type, proofPath);
    }

    public Transaction add(int userId, String description, long amount, TransactionType type,
                           String proofPath) throws DomainException {
        Check.id(userId);
        String desc = Check.text(description, "Keterangan");
        if (type == null) {
            throw new ValidationException("Tipe transaksi wajib dipilih");
        }
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih dari 0");
        }
        String proof = (proofPath == null || proofPath.isBlank()) ? null : proofPath;
        return transactions.save(userId, desc, amount, type, proof);
    }

    public Transaction getById(int id) throws DomainException {
        Check.id(id);
        return transactions.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaksi", id));
    }

    /** Hapus transaksi; hanya pemilik yang boleh menghapus. */
    public Transaction delete(int requesterId, int id) throws DomainException {
        Transaction t = getById(id);
        if (t.getUserId() != requesterId) {
            throw new ValidationException("Anda tidak berhak menghapus transaksi ini");
        }
        transactions.deleteById(id);
        return t;
    }

    public List<Transaction> listTransactions(int userId, String keyword, TransactionTypeFilter filter,
                                              SortOption sort) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase();
        TransactionTypeFilter f = filter == null ? TransactionTypeFilter.ALL : filter;
        SortOption s = sort == null ? SortOption.NEWEST_FIRST : sort;
        return transactions.findByUserId(userId).stream()
                .filter(t -> key.isEmpty() || t.getDescription().toLowerCase().contains(key))
                .filter(f::matches)
                .sorted(s.comparator())
                .toList();
    }

    public Summary summary(int userId) {
        List<Transaction> all = transactions.findByUserId(userId);
        long income = all.stream().filter(t -> t.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount).sum();
        long expense = all.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToLong(Transaction::getAmount).sum();
        return new Summary(all.size(), income, expense);
    }

    public long getBalance(int userId) {
        return summary(userId).balance();
    }
}
