package com.edusphere.service;

import com.edusphere.dto.AdminUserForm;
import com.edusphere.dto.PasswordForm;
import com.edusphere.dto.ProfileForm;
import com.edusphere.dto.RegisterForm;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;

import java.util.List;

public interface UserService {
    User register(RegisterForm form);
    User createByAdmin(Long adminId, AdminUserForm form);
    User getById(Long userId);
    List<User> search(String query);
    void changeRole(Long adminId, Long targetId, Role role);
    void setEnabled(Long adminId, Long targetId, boolean enabled);
    void updateProfile(Long userId, ProfileForm form);
    void changePassword(Long userId, PasswordForm form);
}
