package com.edusphere.entity;

import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.Locale;
import java.util.Objects;

/**
 * Пользователь платформы. Роль — enum (а не подклассы Student/Teacher): это проще и надёжнее для Spring Security.
 * ИНКАПСУЛЯЦИЯ: нет сеттеров; роль, блокировка и пароль меняются только контролируемыми методами.
 */
@Entity
@Table(name = "users",
        uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
        indexes = @Index(name = "idx_users_role", columnList = "role"))
public class User extends BaseEntity {

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, length = 120)
    private String email;

    /** Только BCrypt-хеш, исходный пароль нигде не хранится. */
    @Column(nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    protected User() { }

    public User(String firstName, String lastName, String email, String passwordHash, Role role) {
        this.firstName = requireText(firstName, "Имя", 60);
        this.lastName = requireText(lastName, "Фамилия", 60);
        this.email = requireText(email, "Email", 120).toLowerCase(Locale.ROOT);
        this.password = requireText(passwordHash, "Пароль", 100);
        this.role = Objects.requireNonNull(role, "Роль обязательна");
        this.enabled = true;
    }

    public void rename(String firstName, String lastName) {
        this.firstName = requireText(firstName, "Имя", 60);
        this.lastName = requireText(lastName, "Фамилия", 60);
    }

    public void changeRole(Role newRole) {
        this.role = Objects.requireNonNull(newRole, "Роль обязательна");
    }

    public void changePasswordHash(String newHash) {
        if (newHash == null || newHash.isBlank()) {
            throw new BusinessException("Пароль не может быть пустым");
        }
        this.password = newHash;
    }

    public void block() { this.enabled = false; }
    public void unblock() { this.enabled = true; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public boolean isEnabled() { return enabled; }
}
