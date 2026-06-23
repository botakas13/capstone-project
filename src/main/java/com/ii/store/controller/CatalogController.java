package com.ii.store.controller;

import com.ii.store.model.Product;
import com.ii.store.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

/**
 * Controller handling public product catalog browsing views and pagination.
 */
@Controller
public class CatalogController {

    private static final Logger logger = LoggerFactory.getLogger(CatalogController.class);
    private final ProductService productService;

    public CatalogController(final ProductService productService) {
        this.productService = productService;
    }

    /**
     * Renders the product storefront grid with built-in data pagination.
     * Integrates with Principal to fetch active Spring Security session contexts.
     */
    @GetMapping("/catalog")
    public String showCatalog(final Model model,
                              final Principal principal,
                              @RequestParam(value = "page", defaultValue = "0") final int page,
                              @RequestParam(value = "size", defaultValue = "10") final int size) {
        logger.info("Catalog view requested.Page: {}, Size: {}", page, size);

        List<Product> products = productService.getCatalogPage(page, size);
        int totalCount = productService.getTotalPages(size);
        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);

        if (principal != null) {
            model.addAttribute("loggedInUser", principal.getName());
        }

        return "catalog";
    }
}
