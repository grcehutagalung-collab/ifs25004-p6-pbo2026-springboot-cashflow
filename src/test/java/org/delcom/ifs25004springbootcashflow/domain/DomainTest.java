package org.delcom.ifs25004springbootcashflow.domain;

import org.delcom.ifs25004springbootcashflow.domain.entity.*;
import org.delcom.ifs25004springbootcashflow.domain.exception.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainTest {
    static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 10, 0);

    static Transaction tx(int id, String desc, long amount, TransactionType type, int minutes, String proof) {
        return new Transaction(id, 1, desc, amount, type, proof, T0.plusMinutes(minutes));
    }

    @Test
    void passwordHasher() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", PasswordHasher.hash("abc"));
        assertTrue(PasswordHasher.verify("abc", PasswordHasher.hash("abc")));
        assertFalse(PasswordHasher.verify("abd", PasswordHasher.hash("abc")));
        assertFalse(PasswordHasher.verify(null, "x"));
        assertFalse(PasswordHasher.verify("abc", null));
    }

    @Test
    void exceptions() {
        assertEquals("x", new DomainException("x").getMessage());
        assertEquals("Transaksi dengan ID 7 tidak ditemukan", new EntityNotFoundException("Transaksi", 7).getMessage());
        assertEquals("bad", new ValidationException("bad").getMessage());
        assertInstanceOf(DomainException.class, new ValidationException("bad"));
    }

    @Test
    void transactionAndType() {
        Transaction in = tx(1, "Gaji", 100, TransactionType.INCOME, 0, "a.png");
        Transaction out = tx(2, "Makan", 40, TransactionType.EXPENSE, 1, null);
        assertTrue(in.hasProof());
        assertFalse(out.hasProof());
        assertFalse(tx(3, "x", 1, TransactionType.INCOME, 0, " ").hasProof());
        assertEquals(100, in.signedAmount());
        assertEquals(-40, out.signedAmount());
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
        assertEquals(1, in.getId());
        assertEquals(1, in.getUserId());
        assertEquals("Gaji", in.getDescription());
        assertEquals(100, in.getAmount());
        assertEquals(TransactionType.INCOME, in.getType());
        assertEquals("a.png", in.getProofPath());
        assertEquals(T0, in.getCreatedAt());
    }

    @Test
    void userCopies() {
        User u = new User(1, "bob", "h", "Bob", Role.USER, null);
        assertFalse(u.isAdmin());
        assertTrue(new User(2, "a", "h", "A", Role.ADMIN, null).isAdmin());
        User p = u.withProfile("Bobby", "h2");
        assertEquals("Bobby", p.getFullName());
        assertEquals("h2", p.getPasswordHash());
        assertEquals("bob", p.getUsername());
        User ph = p.withPhoto("p.png");
        assertEquals("p.png", ph.getPhotoPath());
        assertEquals(Role.USER, ph.getRole());
        assertEquals(1, ph.getId());
    }

    @Test
    void sortOptions() {
        List<Transaction> all = List.of(
                tx(1, "banana", 300, TransactionType.INCOME, 5, null),
                tx(2, "Apple", 100, TransactionType.EXPENSE, 10, null),
                tx(3, "cherry", 200, TransactionType.INCOME, 1, null));
        assertEquals(List.of(2, 1, 3), ids(all, SortOption.NEWEST_FIRST));
        assertEquals(List.of(3, 1, 2), ids(all, SortOption.OLDEST_FIRST));
        assertEquals(List.of(1, 3, 2), ids(all, SortOption.AMOUNT_HIGHEST));
        assertEquals(List.of(2, 3, 1), ids(all, SortOption.AMOUNT_LOWEST));
        assertEquals(List.of(2, 1, 3), ids(all, SortOption.DESCRIPTION_AZ));
        for (SortOption s : SortOption.values()) {
            assertFalse(s.label().isBlank());
        }
    }

    private static List<Integer> ids(List<Transaction> src, SortOption sort) {
        List<Transaction> copy = new ArrayList<>(src);
        copy.sort(sort.comparator());
        return copy.stream().map(Transaction::getId).toList();
    }

    @Test
    void filter() {
        Transaction in = tx(1, "a", 1, TransactionType.INCOME, 0, null);
        Transaction out = tx(2, "b", 1, TransactionType.EXPENSE, 0, null);
        assertTrue(TransactionTypeFilter.ALL.matches(in) && TransactionTypeFilter.ALL.matches(out));
        assertTrue(TransactionTypeFilter.INCOME.matches(in));
        assertFalse(TransactionTypeFilter.INCOME.matches(out));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(out));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(in));
        assertEquals("Semua", TransactionTypeFilter.ALL.label());
    }

    @Test
    void aiRecord() {
        AiGeneratedTransaction a = new AiGeneratedTransaction("x", 5, TransactionType.INCOME);
        assertEquals("x", a.description());
        assertEquals(5, a.amount());
        assertEquals(TransactionType.INCOME, a.type());
    }
}
