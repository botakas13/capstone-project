package com.ii.store.controller;


import com.ii.store.model.User;
import com.ii.store.service.UserService;
import com.ii.store.util.ConnectionPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Controller handles user profile interactions, metadata management,
 * and delivery contact information modifications.
 */
@Controller
public class ProfileController {

    @Autowired
    private UserService userService;

    /**
     * Displays the personal account cabinet dashboard containing active credentials.
     * Redirects unauthenticated requests back to the security login interceptor.
     *
     * @param model     the Spring MVC data context payload holder pipeline
     * @param principal the container security context authentication token handle
     * @return the destination logical view name configuration string
     */
    @GetMapping("/profile")
    public String showProfile(final Model model, final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        model.addAttribute("user", currentUser);
        model.addAttribute("userEmail", currentUser.getEmail());
        model.addAttribute("loggedInUser", currentUser.getUserName());
        model.addAttribute("userRole", currentUser.getRole().name());

        return "profile";
    }

    /**
     * Persists a newly declared transactional delivery address layout matching
     * the active user credentials into the database table logs.
     *
     * @param phone     the target delivery contact phone sequence string
     * @param city      the target shipping boundary city marker name
     * @param street    the target shipping route street identifier segment
     * @param building  the target building geographic entity structural label
     * @param apartment the internal room or private apartment index unit
     * @param principal the container security context authentication token handle
     * @return the redirection view execution destination command string
     */
    @PostMapping("/profile/address")
    public String saveAddress(@RequestParam("phone") final String phone,
                              @RequestParam("city") final String city,
                              @RequestParam("street") final String street,
                              @RequestParam("building") final String building,
                              @RequestParam("apartment") final String apartment,
                              Principal principal) {
        if (principal == null) return "redirect:/login";

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();

        String sql = "INSERT INTO addresses (user_id, phone, city, street, building, apartment) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionPool.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, currentUser.getId());
            stmt.setString(2, phone);
            stmt.setString(3, city);
            stmt.setString(4, street);
            stmt.setString(5, building);
            stmt.setString(6, apartment);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "redirect:/profile?success=true";
    }
}

