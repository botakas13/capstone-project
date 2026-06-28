package com.ii.store.controller;


import com.ii.store.model.User;
import com.ii.store.service.UserService;
import com.ii.store.util.ConnectionPool;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Отображает личный кабинет пользователя с его данными.
     */
    @GetMapping("/profile")
    public String showProfile(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        model.addAttribute("user", currentUser);
        model.addAttribute("userEmail", currentUser.getEmail());
        model.addAttribute("loggedInUser", currentUser.getUserName());
        model.addAttribute("userRole", currentUser.getRole().name());

        return "profile"; // откроет файл profile.html
    }

    /**
     * Сохраняет новый адрес доставки в базу данных (таблица addresses).
     */
    @PostMapping("/profile/address")
    public String saveAddress(@RequestParam("phone") String phone,
                              @RequestParam("city") String city,
                              @RequestParam("street") String street,
                              @RequestParam("building") String building,
                              @RequestParam("apartment") String apartment,
                              Principal principal) {
        if (principal == null) return "redirect:/login";

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();

        // Прямой JDBC-запрос на вставку адреса в вашу таблицу addresses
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

