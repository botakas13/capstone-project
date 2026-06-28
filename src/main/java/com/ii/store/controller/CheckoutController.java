package com.ii.store.controller;

import com.ii.store.model.Cart;
import com.ii.store.model.User;
import com.ii.store.service.CartService;
import com.ii.store.service.OrderService;
import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller handling the checkout and payment process routing for active customer sessions.
 * Interacts directly with business services to evaluate order contexts.
 */
@Controller
public class CheckoutController {
    private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);
    private final CartService cartService;
    private final UserService userService;
private final OrderService orderService;
    /**
     * Injects core cart and user business logic dependencies.
     */
    public CheckoutController(final CartService cartService, final UserService userService, final OrderService orderService) {
        this.cartService = cartService;
        this.userService = userService;
        this.orderService = orderService;
    }

    /**
     * Renders the final checkout order overview and mock payment gateway confirmation page.
     *
     * @param model     the Spring MVC model map context descriptor
     * @param principal the active security identity context descriptor
     * @return the execution path string pointing to the checkout view template
     */
    @GetMapping("/checkout")
    public String showCheckoutPage(final Model model, final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        logger.info("Checkout pipeline initiated for user: {}", principal.getName());

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User context lost"));

        Cart cart = cartService.getCartByUserId(currentUser.getId());
        double cartTotal = cartService.calculateCartTotal(cart);

        model.addAttribute("loggedInUser", principal.getName());
        model.addAttribute("cartItems", cart.getItems());
        model.addAttribute("cartTotal", cartTotal);

        model.addAttribute("loggedInUser", principal.getName());
        model.addAttribute("userRole", currentUser.getRole().name());
        return "checkout";
    }

    /**
     * Captures finalized billing form configurations and processes database checkout pipelines.
     * Bounces back to catalog storefront maps with context success flags upon proper execution.
     *
     * @param city      the delivery city boundary inputs
     * @param street    the targeted location street mappings
     * @param building  the structural target destination coordinates code
     * @param phone     the delivery target phone connection context details
     * @param principal the authenticated active entity tracking profile context
     * @return a context view path mapping redirecting users to successful endpoints
     */
    @PostMapping("/checkout/submit")
    public String submitOrderPayment(@RequestParam("city") final String city,
                                     @RequestParam("street") final String street,
                                     @RequestParam("building") final String building,
                                     @RequestParam("phone") final String phone,
                                     final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        Cart cart = cartService.getCartByUserId(currentUser.getId());
        double cartTotal = cartService.calculateCartTotal(cart);

        boolean success = orderService.processOrderPayment(
                currentUser.getId(), cart.getId(), phone, city, street, building, cartTotal);

        if (success) {
            logger.info("Order successfully verified and compiled for user session: {}", principal.getName());
            return "redirect:/catalog?checkoutStatus=success";
        } else {
            logger.warn("Order creation workflow context rejected for user session: {}", principal.getName());
            return "redirect:/cart?error=checkout_failed";
        }
    }
}
