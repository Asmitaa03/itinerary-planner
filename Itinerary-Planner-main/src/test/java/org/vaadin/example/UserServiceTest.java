package org.vaadin.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.vaadin.example.model.User;
import org.vaadin.example.repositories.UserRepository;
import org.vaadin.example.service.UserService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class UserServiceTest {

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @BeforeEach
    void setUp() {
        when(userRepository.findByUsername("existinguser")).thenReturn(Optional.of(new User("existinguser", "hashed")));
        when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
    }

    @Test
    void registerUser_returnsBadRequest_whenUsernameTaken() {
        ResponseEntity<String> response = userService.registerUser("existinguser", "password123");
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Username already taken. Please choose another.", response.getBody());
    }

    @Test
    void registerUser_returnsCreated_andSavesUser_whenUsernameAvailable() {
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<String> response = userService.registerUser("newuser", "password123");

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("User registered successfully.", response.getBody());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void authenticateUser_returnsUnauthorized_whenUserNotFound() {
        ResponseEntity<String> response = userService.authenticateUser("nonexistent", "password");
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("User Not Found", response.getBody());
    }

    @Test
    void authenticateUser_returnsUnauthorized_whenPasswordInvalid() {
        String validHash = new BCryptPasswordEncoder().encode("correctpassword");
        User user = new User("validuser", validHash);
        when(userRepository.findByUsername("validuser")).thenReturn(Optional.of(user));

        ResponseEntity<String> response = userService.authenticateUser("validuser", "wrongpassword");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid Credentials", response.getBody());
    }

    @Test
    void authenticateUser_returnsOk_whenCredentialsMatch() {
        String validHash = new BCryptPasswordEncoder().encode("correctpassword");
        User user = new User("validuser", validHash);
        when(userRepository.findByUsername("validuser")).thenReturn(Optional.of(user));

        ResponseEntity<String> response = userService.authenticateUser("validuser", "correctpassword");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Login successful", response.getBody());
    }
}
