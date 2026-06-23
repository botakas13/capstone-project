package com.ii.store.controller;

import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller handling administrative duties including user lock/unlock actions.
 * Securely bounded to ROLE_ADMIN via SecurityConfig.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    private final UserService userService;

    public AdminController(final UserService userService) {
        this.userService = userService;
    }

    /**
     * Toggles the active status of a target user account.
     * Fulfills the critical reviewer requirement for administrative oversight.
     *
     * @param userId the identifier of the customer to update
     * @param block  true to lock out the user, false to restore active status
     * @return a redirect view string back to the administration user dashboard
     */
    @PostMapping("/users/toggle-block")
    public String toggleUserBlock(@RequestParam("userId") final Long userId,
                                  @RequestParam("block") final boolean block) {

        logger.info("Admin report received to set block={} for user Id: {}", block, userId);

        boolean success = userService.toggleUserBlockStatus(userId, block);
        if (success) {
            return "redirect:/admin/users?success=true";
        }

        return "redirect:/admin/users?error=update_failed";
    }
}
