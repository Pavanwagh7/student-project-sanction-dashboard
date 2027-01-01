package com.pavanwagh.dashboard.service;


import com.pavanwagh.dashboard.entity.User;
import com.pavanwagh.dashboard.enums.RoleEnum;
import com.pavanwagh.dashboard.repository.StudentRepository;
import com.pavanwagh.dashboard.repository.UserRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    // Mock All the Repositories you want to mock
    @Mock private UserRepository userRepository; // Repository to be mocked
    @Mock private StudentRepository studentRepository;

    @InjectMocks // It does do UserService userService = new UserService(userRepository,studentRepository);
    private UserService userService;

    @Test
    @DisplayName("Should return user when valid id exists")
    void getUserByIdFoundTest () {
        // Create dummy user
        User expectedUser = new User("pavan@xmal.com", "Pavanwagh@7350", "Pavan Wagh", "ETC", RoleEnum.STUDENT);

        when(userRepository.findById(1L)).thenReturn(Optional.of(expectedUser));

        User result = userService.getUserById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("pavan@xmal.com");
        assertThat(result.getFullName()).isEqualTo("Pavan Wagh");
        assertThat(result.getDepartment()).isEqualTo("ETC");assertThat(result.getEmail()).isEqualTo("pavan@xmal.com");
        assertThat(result.getPassword()).isEqualTo("Pavanwagh@7350");
        assertThat(result.getRole()).isEqualTo(RoleEnum.STUDENT);

        verify(userRepository,times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should return null when user id is not found")
    void getUserByIdNotFoundTest () {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        User result = userService.getUserById(99L);

        // Assert
        assertThat(result).isNull();
        verify(userRepository,times(1)).findById(99L);
    }

    @Test
    @DisplayName("Should return user id when email exists and password matches")
    void loginSuccessTest() {
        // Arrange: encode password like registration() does + spy User to stub generated id
        String rawPassword = "Secret@123";
        String hashedPassword = new BCryptPasswordEncoder().encode(rawPassword);

        User expectedUser = spy(new User("pavan@example.com", hashedPassword, "Pavan Wagh", "ETC", RoleEnum.STUDENT));
        doReturn(1L).when(expectedUser).getId();

        when(userRepository.findByEmail("pavan@example.com")).thenReturn(expectedUser);

        // Act: actually call the real service method!
        Long actualUserId = userService.login("pavan@example.com", rawPassword);

        // Assert & Verify
        assertThat(actualUserId).isEqualTo(1L);
        verify(userRepository, times(1)).findByEmail("pavan@example.com");
    }

    @Test
    @DisplayName("Should return null when password does not match")
    void loginWrongPasswordTest() {
        String hashedPassword = new BCryptPasswordEncoder().encode("Secret@123");
        User expectedUser = new User("pavan@example.com", hashedPassword, "Pavan Wagh", "ETC", RoleEnum.STUDENT);

        when(userRepository.findByEmail("pavan@example.com")).thenReturn(expectedUser);

        Long actualUserId = userService.login("pavan@example.com", "WrongPassword");

        assertThat(actualUserId).isNull();
        verify(userRepository, times(1)).findByEmail("pavan@example.com");
    }

    @Test
    @DisplayName("Should return null when email is not found")
    void loginUserNotFoundTest() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(null);

        Long actualUserId = userService.login("unknown@example.com", "Secret@123");

        assertThat(actualUserId).isNull();
        verify(userRepository, times(1)).findByEmail("unknown@example.com");
    }
}