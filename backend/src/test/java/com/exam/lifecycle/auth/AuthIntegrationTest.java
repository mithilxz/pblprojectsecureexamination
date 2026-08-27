package com.exam.lifecycle.auth;

import com.exam.lifecycle.domain.entity.ERole;
import com.exam.lifecycle.domain.entity.Role;
import com.exam.lifecycle.domain.entity.User;
import com.exam.lifecycle.dto.auth.LoginRequest;
import com.exam.lifecycle.dto.auth.RegisterRequest;
import com.exam.lifecycle.repository.RoleRepository;
import com.exam.lifecycle.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Seed roles
        roleRepository.save(new Role(ERole.ROLE_ADMIN));
        roleRepository.save(new Role(ERole.ROLE_FACULTY));
        roleRepository.save(new Role(ERole.ROLE_EXAM_CONTROLLER));
    }

    @Test
    @DisplayName("Should successfully register new user with BCrypt hashed password")
    void testRegisterUserSuccess() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "professor_smith",
                "smith@university.edu",
                "SecurePassword123",
                Set.of("faculty")
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("User registered successfully")));

        assertTrue(userRepository.existsByUsername("professor_smith"));
        User user = userRepository.findByUsername("professor_smith").orElseThrow();

        // Verify password is NOT stored as plaintext and matches BCrypt hash
        assertNotEquals("SecurePassword123", user.getPassword());
        assertTrue(passwordEncoder.matches("SecurePassword123", user.getPassword()));
        assertEquals(1, user.getRoles().size());
        assertEquals(ERole.ROLE_FACULTY, user.getRoles().iterator().next().getName());
    }

    @Test
    @DisplayName("Should successfully authenticate user and return signed JWT token")
    void testLoginSuccess() throws Exception {
        // Register user
        RegisterRequest registerReq = new RegisterRequest(
                "admin_user",
                "admin@university.edu",
                "AdminPassword123",
                Set.of("admin")
        );
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerReq)));

        // Login
        LoginRequest loginReq = new LoginRequest("admin_user", "AdminPassword123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.type", is("Bearer")))
                .andExpect(jsonPath("$.username", is("admin_user")))
                .andExpect(jsonPath("$.roles", hasItem("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("Should reject authentication attempt with invalid password")
    void testLoginInvalidPasswordFails() throws Exception {
        RegisterRequest registerReq = new RegisterRequest(
                "controller_jane",
                "jane@university.edu",
                "CorrectPassword",
                Set.of("controller")
        );
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerReq)));

        // Attempt login with wrong password
        LoginRequest loginReq = new LoginRequest("controller_jane", "WrongPassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isUnauthorized());
    }
}
