package com.edusphere.service;

import com.edusphere.TestData;
import com.edusphere.dto.RegisterForm;
import com.edusphere.entity.User;
import com.edusphere.enums.Role;
import com.edusphere.exception.BusinessException;
import com.edusphere.exception.EmailAlreadyUsedException;
import com.edusphere.repository.UserRepository;
import com.edusphere.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserServiceImpl userService;

    private RegisterForm form() {
        RegisterForm form = new RegisterForm();
        form.setFirstName("Иван");
        form.setLastName("Иванов");
        form.setEmail("ivan@example.com");
        form.setPassword("Password1");
        form.setConfirmPassword("Password1");
        return form;
    }

    @Test
    void register_createsStudentWithHashedPassword() {
        when(userRepository.existsByEmailIgnoreCase("ivan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("BCRYPT_HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User user = userService.register(form());

        assertEquals(Role.STUDENT, user.getRole());          // самостоятельная регистрация = только STUDENT
        assertEquals("BCRYPT_HASH", user.getPassword());      // в БД попадает только хеш
        assertNotEquals("Password1", user.getPassword());
        assertEquals("ivan@example.com", user.getEmail());
    }

    @Test
    void register_duplicateEmail_isRejected() {
        when(userRepository.existsByEmailIgnoreCase("ivan@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class, () -> userService.register(form()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changeRole_ownRole_isRejected() {
        User admin = TestData.user(1L, Role.ADMIN);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(BusinessException.class, () -> userService.changeRole(1L, 1L, Role.STUDENT));
    }

    @Test
    void changeRole_byNonAdmin_isDenied() {
        User student = TestData.user(5L, Role.STUDENT);
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));

        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> userService.changeRole(5L, 6L, Role.ADMIN));
    }
}
