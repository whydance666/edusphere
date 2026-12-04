package com.edusphere.service.impl;

import com.edusphere.dto.AdminUserForm;
import com.edusphere.dto.PasswordForm;
import com.edusphere.dto.ProfileForm;
import com.edusphere.dto.RegisterForm;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import com.edusphere.exception.EmailAlreadyUsedException;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.UserRepository;
import com.edusphere.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(RegisterForm form) {
        // Самостоятельная регистрация всегда создаёт студента.
        return createUser(form.getFirstName(), form.getLastName(), form.getEmail(), form.getPassword(), Role.STUDENT);
    }

    @Override
    public User createByAdmin(Long adminId, AdminUserForm form) {
        requireAdmin(adminId);
        return createUser(form.getFirstName(), form.getLastName(), form.getEmail(), form.getPassword(), form.getRole());
    }

    private User createUser(String firstName, String lastName, String email, String rawPassword, Role role) {
        String normalizedEmail = email == null ? "" : email.trim();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyUsedException();
        }
        User user = new User(firstName, lastName, normalizedEmail, passwordEncoder.encode(rawPassword), role);
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> search(String query) {
        if (query == null || query.isBlank()) {
            return userRepository.findAllByOrderByCreatedAtDesc();
        }
        return userRepository.search(query.trim());
    }

    @Override
    public void changeRole(Long adminId, Long targetId, Role role) {
        requireAdmin(adminId);
        if (adminId.equals(targetId)) {
            throw new BusinessException("Нельзя изменить собственную роль");
        }
        getById(targetId).changeRole(role);
    }

    @Override
    public void setEnabled(Long adminId, Long targetId, boolean enabled) {
        requireAdmin(adminId);
        if (adminId.equals(targetId)) {
            throw new BusinessException("Нельзя заблокировать собственную учётную запись");
        }
        User target = getById(targetId);
        if (enabled) target.unblock(); else target.block();
    }

    @Override
    public void updateProfile(Long userId, ProfileForm form) {
        getById(userId).rename(form.getFirstName(), form.getLastName());
    }

    @Override
    public void changePassword(Long userId, PasswordForm form) {
        User user = getById(userId);
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Текущий пароль указан неверно");
        }
        user.changePasswordHash(passwordEncoder.encode(form.getNewPassword()));
    }

    private void requireAdmin(Long adminId) {
        User admin = getById(adminId);
        if (admin.getRole() != Role.ADMIN) {
            throw new org.springframework.security.access.AccessDeniedException("Только для администратора");
        }
    }
}
