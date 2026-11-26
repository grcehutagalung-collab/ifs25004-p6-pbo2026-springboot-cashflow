package org.delcom.ifs18000springbootcashflow.usecase;

import org.delcom.ifs18000springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs18000springbootcashflow.domain.entity.User;
import org.delcom.ifs18000springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs18000springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs18000springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs18000springbootcashflow.domain.repository.IUserRepository;

import java.util.List;

public class UserUseCase {
    private final IUserRepository users;

    public UserUseCase(IUserRepository users) {
        this.users = users;
    }

    public List<User> listUsers() {
        return users.findAll();
    }

    public User getUser(int id) throws DomainException {
        Check.id(id);
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    /** newPassword kosong/null = password tidak diubah. */
    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User user = getUser(id);
        String full = Check.text(fullName, "Nama lengkap");
        String hash = user.getPasswordHash();
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < AuthUseCase.MIN_PASSWORD) {
                throw new ValidationException("Password minimal " + AuthUseCase.MIN_PASSWORD + " karakter");
            }
            hash = PasswordHasher.hash(newPassword);
        }
        return users.update(user.withProfile(full, hash));
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        User user = getUser(id);
        Check.text(photoPath, "Path foto");
        return users.update(user.withPhoto(photoPath));
    }
}
