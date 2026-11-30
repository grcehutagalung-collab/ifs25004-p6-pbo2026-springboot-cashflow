package org.delcom.ifs25004springbootcashflow.adapter.repository;

import org.delcom.ifs25004springbootcashflow.domain.entity.*;
import org.delcom.ifs25004springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Menguji implementasi InMemory dan JDBC (H2) terhadap kontrak yang sama. */
class RepositoryTest {
    DataSource ds;

    @BeforeEach
    void setUp() {
        ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds); // idempotent
    }

    @Test
    void inMemoryUsers() {
        verifyUsers(new UserRepository());
    }

    @Test
    void jdbcUsers() {
        verifyUsers(new JdbcUserRepository(ds));
    }

    @Test
    void inMemoryTransactions() {
        verifyTransactions(new TransactionRepository(), new UserRepository());
    }

    @Test
    void jdbcTransactions() {
        verifyTransactions(new JdbcTransactionRepository(ds), new JdbcUserRepository(ds));
    }

    void verifyUsers(IUserRepository repo) {
        User a = repo.save("alice", "h1", "Alice", Role.ADMIN);
        User b = repo.save("bob", "h2", "Bob", Role.USER);
        assertNotEquals(a.getId(), b.getId());

        assertEquals("alice", repo.findById(a.getId()).orElseThrow().getUsername());
        assertTrue(repo.findById(999).isEmpty());
        assertEquals("Bob", repo.findByUsername("bob").orElseThrow().getFullName());
        assertTrue(repo.findByUsername("nobody").isEmpty());
        assertEquals(2, repo.findAll().size());
        assertEquals(1, repo.findBy(u -> u.getRole() == Role.ADMIN).size());

        User updated = repo.update(b.withProfile("Bobby", "h9").withPhoto("x.png"));
        User loaded = repo.findById(b.getId()).orElseThrow();
        assertEquals("Bobby", loaded.getFullName());
        assertEquals("h9", loaded.getPasswordHash());
        assertEquals("x.png", loaded.getPhotoPath());
        assertEquals(updated.getId(), loaded.getId());

        assertTrue(repo.deleteById(b.getId()));
        assertFalse(repo.deleteById(b.getId()));
        assertEquals(1, repo.findAll().size());
    }

    void verifyTransactions(ITransactionRepository repo, IUserRepository users) {
        User u1 = users.save("u1", "h", "U1", Role.USER);
        User u2 = users.save("u2", "h", "U2", Role.USER);

        Transaction t1 = repo.save(u1.getId(), "Gaji", 5_000_000, TransactionType.INCOME, null);
        Transaction t2 = repo.save(u1.getId(), "Makan", 25_000, TransactionType.EXPENSE, "bukti.png");
        repo.save(u2.getId(), "Lain", 1, TransactionType.INCOME, null);

        Transaction loaded = repo.findById(t2.getId()).orElseThrow();
        assertEquals("Makan", loaded.getDescription());
        assertEquals(25_000, loaded.getAmount());
        assertEquals(TransactionType.EXPENSE, loaded.getType());
        assertEquals("bukti.png", loaded.getProofPath());
        assertNotNull(loaded.getCreatedAt());
        assertNull(repo.findById(t1.getId()).orElseThrow().getProofPath());
        assertTrue(repo.findById(999).isEmpty());

        assertEquals(3, repo.findAll().size());
        assertEquals(2, repo.findByUserId(u1.getId()).size());
        assertEquals(1, repo.findByUserId(u2.getId()).size());
        assertEquals(0, repo.findByUserId(12345).size());
        assertEquals(2, repo.findBy(t -> t.getType() == TransactionType.INCOME).size());

        assertTrue(repo.deleteById(t1.getId()));
        assertFalse(repo.deleteById(t1.getId()));
        assertEquals(2, repo.findAll().size());
    }

    @Test
    void jdbcOrdersNewestFirst() throws InterruptedException {
        JdbcUserRepository users = new JdbcUserRepository(ds);
        JdbcTransactionRepository repo = new JdbcTransactionRepository(ds);
        User u = users.save("u", "h", "U", Role.USER);
        Transaction first = repo.save(u.getId(), "pertama", 1, TransactionType.INCOME, null);
        Thread.sleep(5);
        Transaction second = repo.save(u.getId(), "kedua", 1, TransactionType.INCOME, null);
        assertEquals(second.getId(), repo.findByUserId(u.getId()).get(0).getId());
        assertEquals(second.getId(), repo.findAll().get(0).getId());
        assertEquals(first.getId(), repo.findAll().get(1).getId());
    }
}
