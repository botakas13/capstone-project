package com.ii.store.controller;

import com.ii.store.model.Order;
import com.ii.store.model.User;
import com.ii.store.service.OrderService;
import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

/**
 * Controller handling user authentication views and language routing.
 */
@Controller
public class AuthController {
    @Autowired
    private UserService userService;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);


//    /**
//     * Injects the underlying core user service implementation.
//     */
//    public AuthController(final UserService userService) {
//        this.userService = userService;
//    }

    /**
     * Redirects the root web request to the explicit login URL path.
     *
     * @return a redirect string pointing to the login route
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    /**
     * Renders the login view for user authentication.
     *
     * @return the name of the Thymeleaf HTML template file
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) final String error,
                            final HttpServletRequest request,
                            final Model model) {
        if (error != null) {
            Object exception = request.getSession().getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);

            if (exception != null && (
                    exception.getClass().getSimpleName().equals("DisabledException") ||
                            exception.getClass().getSimpleName().equals("LockedException") ||
                            exception.toString().toLowerCase().contains("disables") ||
                            exception.toString().toLowerCase().contains("locked"))) {

                model.addAttribute("isLocked", true);
            } else {
                model.addAttribute("isBadCredentials", true);
            }
        }
        return "login";
    }

    /**
     * Renders the registration view for new user creation.
     *
     * @return the name of the Thymeleaf HTML template file for the registration page
     */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /**
     * Processes new user registration requests with strict server-side validation.
     */
    @PostMapping("/register")
    public String processRegister(@RequestParam("username") final String username,
                                  @RequestParam("email") final String email,
                                  @RequestParam("password") final String password,
                                  final Model model) {
        if (username.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
            model.addAttribute("error", "All fields are mandatory and cannot be empty.");

            return "register";
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            model.addAttribute("error", "Please provide a valid email address (e.g., user@example.com).");
            return "register";
        }
        User user = new User();
        user.setUserName(username);
        user.setEmail(email);
        user.setPassword(password);

        if (userService.registerUser(user)) {
            return "redirect:/login?success=true";
        }

        model.addAttribute("error", "Registration failed. Username might be already taken.");
        return "register";
    }

    /**
     * Renders the administrative user accounts management dashboard.
     * Fetches all registered system profiles for block and unblock mitigation.
     *
     * @param model the shared view context container mapping user entities collections
     * @return the logical identification string path referencing the admin users template
     */
    @GetMapping("/admin/users")
    public String showUsersDashboard(final Model model) {
        logger.info("Admin dashboard requested: Loading global users table.");

        final List<User> userList = userService.getAllUsers();

        model.addAttribute("users", userList);

        return "admin-users";
    }
}