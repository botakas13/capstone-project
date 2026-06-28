package com.ii.store.controller;

import com.ii.store.model.Product;
import com.ii.store.model.User;
import com.ii.store.service.ProductService;
import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

/**
 * Controller handling public product catalog browsing views and pagination.
 */
@Controller
public class CatalogController {

    private static final Logger logger = LoggerFactory.getLogger(CatalogController.class);
    private final ProductService productService;
    private final UserService userService;

    // 2. ИЗМЕНЯЕМ КОНСТРУКТОР: внедряем оба сервиса одновременно
    public CatalogController(final ProductService productService, final UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    /**
     * Renders the product storefront grid with built-in data pagination.
     * Integrates with Principal to fetch active Spring Security session contexts.
     */
    @GetMapping("/catalog")
    public String showCatalog(final Model model,
                              final Principal principal,
                              @RequestParam(value = "page", defaultValue = "1") final int page,
                              @RequestParam(value = "size", defaultValue = "3") final int size,
                              @RequestParam(value = "addedProductId", required = false) final Long addedProductId) {
        logger.info("Catalog view requested.Page: {}, Size: {}", page, size);

        List<Product> products = productService.getCatalogPage(page, size);
        //int totalCount = productService.getTotalPages(size);
        int totalPages = productService.getTotalPages(size);

        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", size);

        if (addedProductId != null) {
            model.addAttribute("justAddedId", addedProductId);
        }

        if (principal != null) {
            model.addAttribute("loggedInUser", principal.getName());

            User currentUser = userService.getUserByUsername(principal.getName()).orElseThrow();
            model.addAttribute("userRole", currentUser.getRole().name()); // Передаст строку "ADMIN" или "CUSTOMER"

        }

        return "catalog";
    }

    /**
     * Renders the detailed view for a single specific product found by its unique ID.
     * Integrates directly with the core business service to retrieve data fields.
     *
     * @param id    the unique identifier of the targeted product
     * @param model the Spring MVC model map used to transfer variables to the UI context
     * @return the name of the Thymeleaf template to render or a redirect string
     */
    @GetMapping("/catalog/product")
    public String showProductDetails(@RequestParam("id") final Long id, final Model model) {
        logger.info("Requested product details for ID: {}", id);

        Optional<Product> productOptional = productService.getProductById(id);

        if (productOptional.isPresent()) {
            model.addAttribute("product", productOptional.get());

            return "product";
        } else {
            logger.warn("Product with ID {} not found, redirecting to catalog", id);

            return "redirect:/catalog";
        }
    }
}
