package org.delcom.ifs18000springbootcashflow.adapter.repository;

import org.delcom.ifs18000springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs18000springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs18000springbootcashflow.domain.repository.ITransactionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class JdbcTransactionRepository implements ITransactionRepository {
    private static final String COLUMNS = "id, user_id, description, amount, type, proof_path, created_at";
    private static final RowMapper<Transaction> MAPPER = (rs, i) -> new Transaction(
            rs.getInt("id"), rs.getInt("user_id"), rs.getString("description"), rs.getLong("amount"),
            TransactionType.valueOf(rs.getString("type")), rs.getString("proof_path"),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcTransactionRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Transaction save(int userId, String description, long amount, TransactionType type, String proofPath) {
        LocalDateTime now = LocalDateTime.now();
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO transactions (user_id, description, amount, type, proof_path, created_at) VALUES (?,?,?,?,?,?)",
                userId, description, amount, type.name(), proofPath, Timestamp.valueOf(now));
        return new Transaction(id, userId, description, amount, type, proofPath, now);
    }

    @Override
    public Optional<Transaction> findById(Integer id) {
        return jdbc.query("SELECT " + COLUMNS + " FROM transactions WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Transaction> findAll() {
        return jdbc.query("SELECT " + COLUMNS + " FROM transactions ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public List<Transaction> findBy(Predicate<Transaction> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return jdbc.query("SELECT " + COLUMNS + " FROM transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC",
                MAPPER, userId);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM transactions WHERE id = ?", id) > 0;
    }
}
