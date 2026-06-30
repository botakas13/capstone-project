package com.ii.store.controller;


import com.ii.store.service.ProductService;
import com.ii.store.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    /**
     * Displays a paginated view of products to authenticated users.
     */
    @GetMapping("/products")
    public String showCatalog(@RequestParam(value = "page", defaultValue = "1") final int page,
                              @RequestParam(value = "size", defaultValue = "9") final int size,
                              final Model model,
                              final Principal principal) {
        model.addAttribute("products", productService.getCatalogPage(page, size));
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productService.getTotalPages(size));

        if (principal != null) {
            model.addAttribute("loggedInUser", principal.getName());

            userService.getUserByUsername(principal.getName()).ifPresent(currentUser ->
                    model.addAttribute("userRole", currentUser.getRole().name())
            );
        }

        return "products";
    }
}
