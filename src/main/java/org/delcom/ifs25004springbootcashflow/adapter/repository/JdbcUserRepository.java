package org.delcom.ifs25004springbootcashflow.adapter.repository;

import org.delcom.ifs25004springbootcashflow.domain.entity.Role;
import org.delcom.ifs25004springbootcashflow.domain.entity.User;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class JdbcUserRepository implements IUserRepository {
    private static final String COLUMNS = "id, username, password_hash, full_name, role, photo_path";
    private static final RowMapper<User> MAPPER = (rs, i) -> new User(
            rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
            rs.getString("full_name"), Role.valueOf(rs.getString("role")), rs.getString("photo_path"));

    private final JdbcTemplate jdbc;

    public JdbcUserRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public User save(String username, String passwordHash, String fullName, Role role) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO users (username, password_hash, full_name, role) VALUES (?,?,?,?)",
                username, passwordHash, fullName, role.name());
        return new User(id, username, passwordHash, fullName, role, null);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query("SELECT " + COLUMNS + " FROM users WHERE username = ?", MAPPER, username).stream().findFirst();
    }

    @Override
    public User update(User user) {
        jdbc.update("UPDATE users SET password_hash = ?, full_name = ?, photo_path = ? WHERE id = ?",
                user.getPasswordHash(), user.getFullName(), user.getPhotoPath(), user.getId());
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return jdbc.query("SELECT " + COLUMNS + " FROM users WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query("SELECT " + COLUMNS + " FROM users ORDER BY id", MAPPER);
    }

    @Override
    public List<User> findBy(Predicate<User> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM users WHERE id = ?", id) > 0;
    }
}
