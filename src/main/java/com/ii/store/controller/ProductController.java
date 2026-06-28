package com.ii.store.controller;


import com.ii.store.service.ProductService;
import com.ii.store.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Controller responsible for managing catalog views, details, and navigation.
 */
@Controller
public class ProductController {

    private final ProductService productService;
    private final UserService userService; // Injected to retrieve user role metadata safely

    /**
     * Injects the core product business logic and user management service layers.
     */
    public ProductController(final ProductService productService, final UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    /**
     * Displays a paginated view of products to authenticated users.
     */
    @GetMapping("/products")
    public String showCatalog(@RequestParam(value = "page", defaultValue = "1") final int page,
                              @RequestParam(value = "size", defaultValue = "9") final int size,
                              final Model model,
                              final Principal principal) {
        model.addAttribute("products", productService.getCatalogPage(page, size)); // в Thymeleaf список товаров, текущую страницу и общее число страниц для рендеринга кнопок
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productService.getTotalPages(size));

        // Injecting userRole validation context to match catalog and cart alignment rule constraints
        if (principal != null) {
            model.addAttribute("loggedInUser", principal.getName());

            userService.getUserByUsername(principal.getName()).ifPresent(currentUser ->
                    model.addAttribute("userRole", currentUser.getRole().name()) // Passes "ADMIN" or "CUSTOMER"
            );
        }

        return "products";
    }
}
