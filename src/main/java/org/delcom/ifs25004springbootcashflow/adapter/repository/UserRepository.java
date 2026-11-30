package org.delcom.ifs25004springbootcashflow.adapter.repository;

import org.delcom.ifs25004springbootcashflow.domain.entity.Role;
import org.delcom.ifs25004springbootcashflow.domain.entity.User;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;

import java.util.Optional;

public class UserRepository extends InMemoryRepository<User, Integer> implements IUserRepository {
    @Override
    public User save(String username, String passwordHash, String fullName, Role role) {
        int id = nextId();
        User u = new User(id, username, passwordHash, fullName, role, null);
        store.put(id, u);
        return u;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return store.values().stream().filter(u -> u.getUsername().equals(username)).findFirst();
    }

    @Override
    public User update(User user) {
        store.put(user.getId(), user);
        return user;
    }
}
