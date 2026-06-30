package com.ii.store.service;

import com.ii.store.dao.UserDao;
import com.ii.store.exception.UserBlockedException;
import com.ii.store.model.Role;
import com.ii.store.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Production implementation of the UserService handling hashing and user verification business logic.
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    @org.springframework.context.annotation.Lazy
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserDao userDao;

    /**
     * {@inheritDoc}
     * Automatically hashes raw user credentials before persisting them into the repository.
     */
    @Override
    public boolean registerUser(final User user) {
        if (user == null || user.getPassword() == null) {
            throw new UserBlockedException("User register failed");
        }

        logger.info("Registering a new customer account into the system: {}", user.getUserName());

        String securePasswordHash = passwordEncoder.encode(user.getPassword());
        user.setPassword(securePasswordHash);

        if (user.getRole() == null) { //++
            user.setRole(Role.CUSTOMER);
        }

        if (user.getLanguage() == null) {
            user.setLanguage("en");
        }

        user.setActive(true);

        return userDao.save(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<User> getUserByUsername(final String username) {
        logger.info("Fetching profile details for username: {}", username);

        return userDao.findByUserName(username);
    }

    /**
     * {@inheritDoc}
     * Blocks or unblocks a customer based on flag inversion logic.
     */
    @Override
    public boolean toggleUserBlockStatus(final Long userId, final boolean block) {
        logger.info("Administrative action triggered: setting block status to {} for user ID: {}", block, userId);
        boolean targetActiveState = !block;

        return userDao.updateActiveStatus(userId, targetActiveState);
    }

    @Override
    public List<User> getAllUsers() {
        logger.info("Fetching all registered users for admin dashboard.");
        return userDao.findAllUsers();
    }

    /**
     * Core Spring Security authentication bridge method.
     * Maps internal JDBC models into standard Spring Security UserDetails contexts.
     *
     * @throws UsernameNotFoundException if the requested username does not exist in the database
     */
    @Override
    public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
        logger.info("Spring Security filter chain triggered authentication check for: {}", username);

        User user = userDao.findByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException("Database lookup failed. Username not found: " + username));

        if (!user.isActive()) {
            logger.warn("Authentication rejected: account '{}' is administratively blocked.", username);
            throw new UserBlockedException("Access denied: user account '" + username + "' is currently blocked by administrator.");
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUserName())
                .password(user.getPassword())
                .authorities(AuthorityUtils.createAuthorityList("ROLE_" + user.getRole().name()))
                .accountLocked(false) //!isAccountNonLocked
                .disabled(false)
                .credentialsExpired(false)
                .accountExpired(false)
                .build();
    }
}

