package org.delcom.ifs18000springbootcashflow.usecase;

import org.delcom.ifs18000springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs18000springbootcashflow.domain.entity.Role;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;

public class AuthUseCase {
    public static final int MIN_PASSWORD = 4;

    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String password, String fullName) throws DomainException {
        String name = Check.text(username, "Username");
        String full = Check.text(fullName, "Nama lengkap");
        Check.text(password, "Password");
        if (password.length() < MIN_PASSWORD) {
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        }
        if (users.findByUsername(name).isPresent()) {
            throw new ValidationException("Username sudah digunakan");
        }
        return users.save(name, PasswordHasher.hash(password), full, Role.USER);
    }

    public User login(String username, String password) throws DomainException {
        String name = Check.text(username, "Username");
        Check.text(password, "Password");
        User user = users.findByUsername(name).orElse(null);
        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new ValidationException("Username atau password salah");
        }
        return user;
    }

    /** Membuat admin dari ROOT_USERNAME / ROOT_PASSWORD bila belum ada. */
    public User ensureRootAdmin(String username, String password) throws DomainException {
        String name = Check.text(username, "Username root");
        Check.text(password, "Password root");
        return users.findByUsername(name).orElseGet(
                () -> users.save(name, PasswordHasher.hash(password), "Administrator", Role.ADMIN));
    }
}
