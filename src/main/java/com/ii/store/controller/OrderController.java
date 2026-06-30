package com.ii.store.controller;

import com.ii.store.dao.AddressDao;
import com.ii.store.model.Address;
import com.ii.store.model.Cart;
import com.ii.store.model.Order;
import com.ii.store.model.User;
import com.ii.store.service.CartService;
import com.ii.store.service.OrderService;
import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

/**
 * Controller orchestration handling secure order checkouts, card validation exceptions,
 * historical purchases tracking, and item return workflows.
 */
@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @Autowired
    private AddressDao addressDao;

    /**
     * Handles payment execution and enforces absolute database cart purge upon order confirmation success.
     */
    @PostMapping("/checkout")
    public String handleOrderCheckout(@RequestParam("cardNumber") final String cardNumber,
                                      @RequestParam(value = "deliveryAddressId") final Long deliveryAddressId,
                                      final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }
        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        Cart cart = cartService.getCartByUserId(currentUser.getId());

        try {
            boolean orderPlaced = orderService.createFinalOrder(currentUser.getId(), cart, deliveryAddressId, cardNumber);

            if (orderPlaced) {
                logger.info("Checkout process finalized for user: {}. Redirecting to tracking streams.", currentUser.getUserName());

                return "redirect:/orders/history?success=true";
            }
        } catch (IllegalArgumentException exc) {
            return "redirect:/cart?error=" + exc.getMessage();
        }
        return "redirect:/cart?error=checkout_failed";
    }

    /**
     * Displays the order history log for the active CUSTOMER role.
     */
    @GetMapping("/history")
    public String showPersonalOrderHistory(final Model model, final Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
        List<Order> historyList = orderService.getOrderHistoryByuserId(currentUser.getId());

        List<Address> userAddresses = addressDao.findByUserId(currentUser.getId()); //+++

        model.addAttribute("orders", historyList);
        model.addAttribute("userAddresses", userAddresses);

        model.addAttribute("loggedInUser", principal.getName());
        model.addAttribute("userRole", currentUser.getRole().name());
        return "orders-history";
    }

    /**
     * Processes a return policy request to flip the tracking state of an active order row to RETURNED.
     */
    @PostMapping("/return")
    public String processProductReturn(@RequestParam("orderId") final Long orderId) {
        boolean returned = orderService.requestProductReturn(orderId);
        if (returned) {
            return "redirect:/orders/history?returned=true";
        }

        return "redirect:/orders/history?error=return_failed";
    }
}

