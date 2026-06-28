package com.ii.store.controller;

import com.ii.store.model.Cart;
import com.ii.store.model.User;
import com.ii.store.service.CartService;
import com.ii.store.service.UserService;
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

    //   private static final Logger logger = LoggerFactory.getLogger(CartController.class);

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
    public String viewCart(final Model model, final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User context lost"));

        Cart cart = cartService.getCartByUserId(currentUser.getId());
        double cartTotal = cartService.calculateCartTotal(cart);

        model.addAttribute("cart", cart);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItems", cart.getItems());

        // CRITICAL FIX: Injecting security and role attributes to unlock Thymeleaf navbar fragments
        model.addAttribute("loggedInUser", principal.getName());

        // This line is mandatory! It passes "ROLE_CUSTOMER" or "ROLE_ADMIN" straight to Thymeleaf
        model.addAttribute("userRole", currentUser.getRole().name());
        return "cart";
    }

    /**
     * Handles dynamic product insertion or quantity increment inside the active shopping cart layout.
     * Processes interaction hooks coming directly from catalog forms or plus increment buttons.
     *
     * @param productId the identifier of the targeted product entity
     * @param principal the active Spring Security user session context object
     * @return a redirection string pointing back to the updated shopping cart interface
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") final Long productId,
                            @RequestParam(value = "fromPage", required = false) final String fromPage,
                            final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        Cart cart = cartService.getCartByUserId(currentUser.getId());

        cartService.addProductToCart(cart.getId(), productId, 1);

        if ("cart".equals(fromPage)) {
            return "redirect:/cart"; // Если нажали ПЛЮС в корзине — остаемся строго в корзине!
        }

        return "redirect:/catalog?addedProductId=" + productId;
    }

    /**
     * Removes an item line entry from the active database cart.
     */
    @PostMapping("/remove")
    public String removeFromCart(@RequestParam("cartItemId") final Long cartItemId) {
        cartService.removeProductFromCart(cartItemId);

        return "redirect:/cart?success=item_removes";
    }

    /**
     * Handles subtraction updates and dynamic item row state reductions inside the shopping cart.
     * Triggers decrements or deletions when row quantity parameters reach zero bounds.
     *
     * @param productId the identifier of the targeted product entity
     * @param action    the functional string operation descriptor (e.g. 'decrease')
     * @param principal the active Spring Security user session context object
     * @return a redirection string pointing back to the updated shopping cart interface
     */
    @PostMapping("/update")
    public String updateCartQuantity(@RequestParam("productId") final Long productId,
                                     @RequestParam("action") final String action,
                                     final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        Cart cart = cartService.getCartByUserId(currentUser.getId());

        if ("decrease".equals(action)) {
            cartService.addProductToCart(cart.getId(), productId, -1);
        }

        return "redirect:/cart";
    }
}
