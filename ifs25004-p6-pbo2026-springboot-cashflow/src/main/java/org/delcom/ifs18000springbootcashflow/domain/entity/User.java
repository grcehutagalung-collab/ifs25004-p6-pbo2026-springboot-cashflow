package org.delcom.ifs18000springbootcashflow.domain.entity;

public class User {
    private final int id;
    private final String username;
    private final String passwordHash;
    private final String fullName;
    private final Role role;
    private final String photoPath;

    public User(int id, String username, String passwordHash, String fullName, Role role, String photoPath) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.photoPath = photoPath;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public String getPhotoPath() { return photoPath; }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public User withProfile(String newFullName, String newPasswordHash) {
        return new User(id, username, newPasswordHash, newFullName, role, photoPath);
    }

    public User withPhoto(String newPhotoPath) {
        return new User(id, username, passwordHash, fullName, role, newPhotoPath);
    }
}
