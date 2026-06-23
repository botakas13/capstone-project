package com.ii.store.controller;

import com.ii.store.model.Cart;
import com.ii.store.model.User;
import com.ii.store.service.CartService;
import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller managing granular user shopping cart sessions and database row modifications.
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    private static final Logger logger = LoggerFactory.getLogger(CartController.class);

    private final CartService cartService;
    private final UserService userService;

    public CartController(final CartService cartService, final UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    /**
     * Renders the customer shopping cart displaying all items and their calculated total price.
     */
    @GetMapping
    public String viewCart(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User context lost"));

        Cart cart = cartService.getCartByUserId(currentUser.getId());
        double cartTotal = cartService.calculateCartTotal(cart);

        model.addAttribute("cart", cart);
        model.addAttribute("cartTotal", cartTotal);

        return "cart";
    }

    /**
     * Adds an item line directly into the database cart items layout.
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") final Long productId,
                            @RequestParam(value = "quantity", defaultValue = "1") final int quantity,
                            final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        Cart cart = cartService.getCartByUserId(currentUser.getId());

        cartService.addProductToCart(cart.getId(), productId, quantity);

        return "redirect:/cart?success=item_added";
    }

    /**
     * Removes an item line entry from the active database cart.
     */
    @PostMapping("/remove")
    public String removeFromCart(@RequestParam("cartItemId") final Long cartItemId) {
        cartService.removeProductFromCart(cartItemId);

        return "redirect:/cart?success=item_removes";
    }
}
