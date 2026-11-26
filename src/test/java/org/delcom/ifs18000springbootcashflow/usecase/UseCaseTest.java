package org.delcom.ifs18000springbootcashflow.usecase;

import org.delcom.ifs18000springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs18000springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs18000springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs18000springbootcashflow.domain.entity.*;
import org.delcom.ifs18000springbootcashflow.domain.exception.*;
import org.delcom.ifs18000springbootcashflow.domain.repository.IFinanceAiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UseCaseTest {
    UserRepository users;
    TransactionRepository txs;
    AuthUseCase auth;
    FinanceUseCase finance;
    UserUseCase userUseCase;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        txs = new TransactionRepository();
        auth = new AuthUseCase(users);
        finance = new FinanceUseCase(txs);
        userUseCase = new UserUseCase(users);
    }

    static String msg(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(DomainException.class, e).getMessage();
    }

    // ---------- Auth ----------
    @Test
    void register() throws Exception {
        User u = auth.register(" bob ", "secret", " Bob B ");
        assertEquals("bob", u.getUsername());
        assertEquals("Bob B", u.getFullName());
        assertEquals(Role.USER, u.getRole());
        assertNotEquals("secret", u.getPasswordHash());
        assertEquals("Username tidak boleh kosong", msg(() -> auth.register(" ", "secret", "x")));
        assertEquals("Nama lengkap tidak boleh kosong", msg(() -> auth.register("a", "secret", null)));
        assertEquals("Password tidak boleh kosong", msg(() -> auth.register("a", "", "x")));
        assertTrue(msg(() -> auth.register("a", "abc", "x")).contains("minimal"));
        assertEquals("Username sudah digunakan", msg(() -> auth.register("bob", "secret", "x")));
    }

    @Test
    void login() throws Exception {
        auth.register("bob", "secret", "Bob");
        assertEquals("bob", auth.login("bob", "secret").getUsername());
        assertEquals("Username atau password salah", msg(() -> auth.login("bob", "wrong")));
        assertEquals("Username atau password salah", msg(() -> auth.login("none", "secret")));
        assertEquals("Username tidak boleh kosong", msg(() -> auth.login("", "x")));
        assertEquals("Password tidak boleh kosong", msg(() -> auth.login("bob", " ")));
    }

    @Test
    void rootAdmin() throws Exception {
        User a = auth.ensureRootAdmin("admin", "admin");
        assertEquals(Role.ADMIN, a.getRole());
        assertSame(a, auth.ensureRootAdmin("admin", "other"));
        assertEquals(1, users.findAll().size());
        assertEquals("Username root tidak boleh kosong", msg(() -> auth.ensureRootAdmin("", "x")));
        assertEquals("Password root tidak boleh kosong", msg(() -> auth.ensureRootAdmin("a", "")));
    }

    // ---------- Finance ----------
    @Test
    void parseAmount() throws Exception {
        assertEquals(1000000, FinanceUseCase.parseAmount("1.000.000"));
        assertEquals(2500, FinanceUseCase.parseAmount(" 2,500 "));
        assertEquals("Jumlah harus berupa angka", msg(() -> FinanceUseCase.parseAmount("abc")));
        assertEquals("Jumlah harus lebih dari 0", msg(() -> FinanceUseCase.parseAmount("0")));
        assertEquals("Jumlah harus lebih dari 0", msg(() -> FinanceUseCase.parseAmount("-5")));
        assertEquals("Jumlah tidak boleh kosong", msg(() -> FinanceUseCase.parseAmount(" ")));
    }

    @Test
    void addTransaction() throws Exception {
        Transaction t = finance.add(1, " Gaji ", "5000000", TransactionType.INCOME, "  ");
        assertEquals("Gaji", t.getDescription());
        assertNull(t.getProofPath());
        assertEquals("p.png", finance.add(1, "x", 10, TransactionType.EXPENSE, "p.png").getProofPath());
        assertNull(finance.add(1, "x", 10, TransactionType.EXPENSE, null).getProofPath());
        assertEquals("ID tidak valid", msg(() -> finance.add(0, "x", 1, TransactionType.INCOME, null)));
        assertEquals("Keterangan tidak boleh kosong", msg(() -> finance.add(1, " ", 1, TransactionType.INCOME, null)));
        assertEquals("Tipe transaksi wajib dipilih", msg(() -> finance.add(1, "x", 1, null, null)));
        assertEquals("Jumlah harus lebih dari 0", msg(() -> finance.add(1, "x", 0, TransactionType.INCOME, null)));
        assertEquals("Jumlah harus berupa angka", msg(() -> finance.add(1, "x", "zz", TransactionType.INCOME, null)));
    }

    @Test
    void getAndDelete() throws Exception {
        Transaction t = finance.add(1, "x", 10, TransactionType.INCOME, null);
        assertEquals(t.getId(), finance.getById(t.getId()).getId());
        assertEquals("ID tidak valid", msg(() -> finance.getById(-1)));
        assertEquals("Transaksi dengan ID 99 tidak ditemukan", msg(() -> finance.getById(99)));
        assertEquals("Anda tidak berhak menghapus transaksi ini", msg(() -> finance.delete(2, t.getId())));
        assertSame(t, finance.delete(1, t.getId()));
        assertEquals("Transaksi dengan ID " + t.getId() + " tidak ditemukan", msg(() -> finance.delete(1, t.getId())));
    }

    @Test
    void listAndSummary() throws Exception {
        finance.add(1, "Gaji bulanan", 5_000_000, TransactionType.INCOME, null);
        finance.add(1, "Makan siang", 25_000, TransactionType.EXPENSE, null);
        finance.add(2, "Punya orang lain", 1, TransactionType.INCOME, null);

        assertEquals(2, finance.listTransactions(1, null, null, null).size());
        assertEquals("Makan siang", finance.listTransactions(1, null, null, null).get(0).getDescription()); // terbaru dulu
        assertEquals(1, finance.listTransactions(1, " GAJI ", TransactionTypeFilter.ALL, SortOption.OLDEST_FIRST).size());
        assertEquals(1, finance.listTransactions(1, "", TransactionTypeFilter.EXPENSE, SortOption.AMOUNT_HIGHEST).size());
        assertEquals(0, finance.listTransactions(1, "zzz", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST).size());

        FinanceUseCase.Summary s = finance.summary(1);
        assertEquals(2, s.count());
        assertEquals(5_000_000, s.income());
        assertEquals(25_000, s.expense());
        assertEquals(4_975_000, s.balance());
        assertEquals(4_975_000, finance.getBalance(1));
        assertEquals(0, finance.getBalance(99));
    }

    // ---------- AI ----------
    @Test
    void aiGenerateAndSave() throws Exception {
        FinanceAiUseCase ai = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
        List<AiGeneratedTransaction> items = ai.generateTransactions("  gaji dan makan  ");
        assertEquals(2, items.size());
        assertEquals("Prompt tidak boleh kosong", msg(() -> ai.generateTransactions(" ")));

        List<Transaction> saved = ai.saveGeneratedTransactions(1, items);
        assertEquals(2, saved.size());
        assertEquals(2, finance.listTransactions(1, "", null, null).size());
        assertEquals("Tidak ada transaksi untuk disimpan", msg(() -> ai.saveGeneratedTransactions(1, List.of())));
        assertEquals("Tidak ada transaksi untuk disimpan", msg(() -> ai.saveGeneratedTransactions(1, null)));

        IFinanceAiService empty = p -> List.of();
        assertEquals("AI tidak menghasilkan transaksi", msg(() -> new FinanceAiUseCase(empty, finance).generateTransactions("x")));
        IFinanceAiService nul = p -> null;
        assertEquals("AI tidak menghasilkan transaksi", msg(() -> new FinanceAiUseCase(nul, finance).generateTransactions("x")));
    }

    @Test
    void inMemoryAiTruncatesLongPrompt() {
        var r = new InMemoryFinanceAiService().generateTransactions("x".repeat(100));
        assertEquals("Pemasukan: " + "x".repeat(40), r.get(0).description());
    }

    // ---------- User ----------
    @Test
    void userUseCase() throws Exception {
        User u = auth.register("bob", "secret", "Bob");
        assertEquals(1, userUseCase.listUsers().size());
        assertEquals("bob", userUseCase.getUser(u.getId()).getUsername());
        assertEquals("ID tidak valid", msg(() -> userUseCase.getUser(0)));
        assertEquals("User dengan ID 9 tidak ditemukan", msg(() -> userUseCase.getUser(9)));

        User changed = userUseCase.updateProfile(u.getId(), "Bobby", "newpass");
        assertEquals("Bobby", changed.getFullName());
        assertEquals(PasswordHasherHolder.hash("newpass"), changed.getPasswordHash());
        User same = userUseCase.updateProfile(u.getId(), "Bob 2", "  ");
        assertEquals(changed.getPasswordHash(), same.getPasswordHash());
        User same2 = userUseCase.updateProfile(u.getId(), "Bob 3", null);
        assertEquals(changed.getPasswordHash(), same2.getPasswordHash());
        assertTrue(msg(() -> userUseCase.updateProfile(u.getId(), "Bob", "abc")).contains("minimal"));
        assertEquals("Nama lengkap tidak boleh kosong", msg(() -> userUseCase.updateProfile(u.getId(), " ", null)));

        assertEquals("p.png", userUseCase.updatePhoto(u.getId(), "p.png").getPhotoPath());
        assertEquals("Path foto tidak boleh kosong", msg(() -> userUseCase.updatePhoto(u.getId(), " ")));
    }

    static final class PasswordHasherHolder {
        static String hash(String s) {
            return org.delcom.ifs18000springbootcashflow.domain.PasswordHasher.hash(s);
        }
    }
}
