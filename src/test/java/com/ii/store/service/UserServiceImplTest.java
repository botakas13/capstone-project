package com.ii.store.service;

import com.ii.store.dao.UserDao;
import com.ii.store.exception.UserBlockedException;
import com.ii.store.model.Role;
import com.ii.store.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserServiceImpl} using JUnit 5 and Mockito frameworks.
 * This class covers positive validation rules, registration parameters mapping,
 * and custom business error exception boundaries handling.
 *
 * @author ii Clothing Team
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new User();

        sampleUser.setId(1L);
        sampleUser.setUserName("tom_ii");
        sampleUser.setPassword("tomPass222");
        sampleUser.setRole(Role.CUSTOMER);
        sampleUser.setActive(true);
    }

    /**
     * Verifies that a valid user is successfully registered, their password is encrypted,
     * and default structural attributes are populated correctly.
     */
    @Test
    @DisplayName("Should successfully register user wit encrypted password and default settings")
    void shouldRegisterUserSuccessfully() {
        when(passwordEncoder.encode("tomPass222")).thenReturn("encryptedHash123");
        when(userDao.save(any(User.class))).thenReturn(true);

        boolean result = userService.registerUser(sampleUser);

        assertTrue(result, "Registration should return true upon success");
        assertEquals("encryptedHash123", sampleUser.getPassword(), "Password must be encoded.");
        assertTrue(sampleUser.isActive(), "New account must be marked active by default.");
        assertEquals("en", sampleUser.getLanguage(), "Default language fallback must be 'en'.");

        verify(passwordEncoder, times(1)).encode("tomPass222");
        verify(userDao, times(1)).save(sampleUser);
    }

    /**
     * Verifies that registering an invalid user reference triggers an UserBlockedException boundary.
     */
    @Test
    @DisplayName("Should throw UserBlockedException when user entity or password context is null")
    void shouldThrowExceptionWhenRegistrationArgumentsAreInvalid() {
        assertThrows(UserBlockedException.class, () -> {
            userService.registerUser(null);
        }, "Should intercept null user instances.");

        User badUser = new User(); // missing password context entirely
        assertThrows(UserBlockedException.class, () -> {
            userService.registerUser(badUser);
        }, "Should intercept null password credentials parameters.");
    }

    /**
     * Verifies that Spring Security bridge loads UserDetails context matching exact credentials database targets.
     */
    @Test
    @DisplayName("Should load correct UserDetails when valid username is authenticated")
    void shouldLoadUserDaoDetailsSuccessfully() {
        when(userDao.findByUserName("tom_ii")).thenReturn(Optional.of(sampleUser));

        UserDetails details = userService.loadUserByUsername("tom_ii");

        assertNotNull(details, "Returned framework wrapper profile metadata context cannot be null.");
        assertEquals("tom_ii", details.getUsername());
        assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }

    /**
     * Verifies that a clean UsernameNotFoundException boundary triggers if database searches reveal absent targets.
     */
    @Test
    @DisplayName("Should throw UsernameNotFoundException when searched username context is absent")
    void shouldThrowExceptionWhenUsernameNotFound() {
        when(userDao.findByUserName("unknown")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername("unknown");
        });
    }

    /**
     * Verifies that the internal custom security boundary UserBlockedException triggers
     * if the requested target account has its active access profiles disabled.
     */
    @Test
    @DisplayName("Should throw UserBlockedException when authenticating account is administratively blocked")
    void shouldThrowExceptionWhenUserIsBlocked() {
        sampleUser.setActive(false);
        when(userDao.findByUserName("tom_ii")).thenReturn(Optional.of(sampleUser));

        UserBlockedException exception = assertThrows(UserBlockedException.class, () -> {
            userService.loadUserByUsername("tom_ii");
        }, "Should stop authentication mapping chain blocks execution.");

        assertTrue(exception.getMessage().contains("blocked by administrator"), "Error message context validation.");
    }
}
