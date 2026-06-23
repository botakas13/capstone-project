package com.ii.store.controller;


import com.ii.store.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller responsible for managing catalog views, details, and navigation.
 */
@Controller
public class ProductController {

    private final ProductService productService;

    /**
     * Injects the core product business logic service layer.
     */
    public ProductController(final ProductService productService) {
        this.productService = productService;
    }

    /**
     * Displays a paginated view of products to authenticated users.
     */
    @GetMapping("/products")
    public String showCatalog(@RequestParam(value = "page", defaultValue = "1") final int page,
                              @RequestParam(value = "size", defaultValue = "9") final int size,
                              final Model model) {
        model.addAttribute("products", productService.getCatalogPage(page, size)); // в Thymeleaf список товаров, текущую страницу и общее число страниц для рендеринга кнопок
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productService.getTotalPages(size));

        return "products";
    }
}
