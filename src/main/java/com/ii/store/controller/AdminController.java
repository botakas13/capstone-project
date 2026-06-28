package com.ii.store.controller;

import com.ii.store.dao.ProductDao;
import com.ii.store.model.Category;
import com.ii.store.model.Order;
import com.ii.store.model.Product;
import com.ii.store.model.User;
import com.ii.store.service.CategoryService;
import com.ii.store.service.OrderService;
import com.ii.store.service.ProductService;
import com.ii.store.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller handling administrative duties including user lock/unlock actions.
 * Securely bounded to ROLE_ADMIN via SecurityConfig.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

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

    /**
     * Renders the isolated administration product management page.
     * Fetches and displays a specific slice of products and layout pagination context.
     *
     * @param page  the requested zero/one-based current page offset (defaults to 1)
     * @param size  the static maximum number of items processing configuration limits per page
     * @param model the shared UI data container mapping attributes to the presentation template
     * @return the logical identification string path referencing the admin catalog storefront template
     */
    @GetMapping("/catalog")
    public String showAdminCatalog(@RequestParam(value = "page", defaultValue = "1") final int page,
                                   @RequestParam(value = "size", defaultValue = "3") final int size,
                                   final Model model) {


        List<Product> products = productService.getCatalogPage(page, size);

        int totalPage = productService.getTotalPages(size);

        model.addAttribute("products", products);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPage);
        model.addAttribute("pageSize", size);

        return "admin-catalog";
    }

    /**
     * Renders the global order management dashboard for administrators.
     * Extracts all customer purchase tracking histories logs.
     *
     * @param model the shared view data container mapping total orders metadata
     * @return the logical template identifier path string referencing the admin orders page
     */
    @GetMapping("/admin-orders")
    public String showGlobalOrders(final Model model) {
        logger.info("Admin orders logs requested: Loading global purchase records.");

        // Вытягиваем все заказы из базы данных через ваш сервис
        List<Order> orderList = orderService.getAllGlobalOrders(); // Проверьте сигнатуру метода в вашем OrderService

        model.addAttribute("orders", orderList);

        return "admin-orders";
    }

    /**
     * Renders the detailed view of a specific customer purchase order configuration.
     * Extracts localized inner items mappings and validation tokens based on the requested order ID.
     *
     * @param id    the unique tracking identifier of the requested order entity
     * @param model the shared UI data container mapping attributes to the view template
     * @return the logical template identifier path referencing the order details layout
     */
    @GetMapping("/orders/view")
    public String viewOrderDetails(@RequestParam("id") final Long id, final Model model) {
        logger.info("Admin requested details for order ID: {}", id);

        // 1. Сначала находим "скелет" заказа через глобальный список, чтобы узнать, какому userId он принадлежит
        final List<Order> allOrders = orderService.getAllGlobalOrders();
        final Optional<Order> skeletonOrder = allOrders.stream()
                .filter(o -> o.getId() != null && o.getId().equals(id))
                .findFirst();

        if (skeletonOrder.isPresent() && skeletonOrder.get().getUserId() != null) {
            final Long customerId = skeletonOrder.get().getUserId();
            final List<Order> fullUserHistory = orderService.getOrderHistoryByuserId(customerId);
            final Optional<Order> realFullOrder = fullUserHistory.stream()
                    .filter(o -> o.getId() != null && o.getId().equals(id))
                    .findFirst();

            if (realFullOrder.isPresent()) {
                model.addAttribute("order", realFullOrder.get());
                model.addAttribute("userRole", "ADMIN");
                return "super-admin-view";
            }
        }
        return "redirect:/admin/admin-orders";
    }

    /**
     * Dispatches a fresh template containing a blank model object to render the item creation view.
     *
     * @param model the Spring MVC holder attribute bundle for transmitting objects to Thymeleaf
     * @return the logical view template name pointing to the creation form HTML file
     */
    @GetMapping("/catalog/add")
    public String showAddProductForm(final Model model) {
        model.addAttribute("product", new Product());

        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);

        return "admin-add-product";
    }

//    /**
//     * Receives populated web form metrics and invokes business services to store a new item.
//     * Redirects back to the primary dashboard endpoint upon successful record processing.
//     *
//     * @param product the data-bound product context captured directly from the client form inputs
//     * @return a redirection instruction keyword routing back to the dashboard directory view
//     */
//    @PostMapping("/catalog/add")
//    public String addProduct(@ModelAttribute("product") final Product product) {
//        productService.save(product);
//        return "redirect:/admin/catalog";
//    }
    /**
     * Receives populated web form metrics and invokes business services to store a new item.
     * Redirects back to the primary dashboard endpoint upon successful record processing.
     *
     * @param name          the fresh textual label modification value assigned to the item
     * @param price         the updated pricing evaluation constraint parameter
     * @param stockQuantity the modification tracking count total state for storage volumes
     * @param description   the detailed textual description log of the product
     * @param categoryId    the underlying identity index parameter representing the selected Category
     * @return a redirection instruction keyword routing back to the dashboard directory view
     */
    @PostMapping("/catalog/add")
    public String addProduct(@RequestParam("name") final String name,
                             @RequestParam("price") final double price,
                             @RequestParam("stockQuantity") final Integer stockQuantity,
                             @RequestParam("description") final String description,
                             @RequestParam("categoryId") final Integer categoryId) { // ДОБАВЛЕНО ТУТ
        logger.info("Processing POST form data to create a brand new product: {}. Category ID: {}", name, categoryId);

        // Получаем объект категории из базы по ID
        Category selectedCategory = categoryService.getCategoryById(Long.valueOf(categoryId));

        // Собираем объект через ваш готовый паттерн Builder
        Product newProduct = new Product.Builder()
                .name(name)
                .price(price)
                .stockQuantity(stockQuantity)
                .description(description)
                .category(selectedCategory) // ДОБАВЛЕНО ТУТ: Привязываем категорию
                .build();

        productService.save(newProduct);

        logger.info("Product successfully created and persisted via admin module.");
        return "redirect:/admin/catalog";
    }


    /**
     * Handles destructive catalog events by processing unique path indicators.
     * Destroys row instances across data access tiers and returns to the catalog catalog refresh.
     *
     * @param id the numerical path variable capturing the target database entry key
     * @return a redirection instruction keyword routing back to the dashboard directory view
     */
    @GetMapping("/catalog/delete")
    public String deleteProduct(@RequestParam("id") final Long id,
                                @RequestParam(value = "page", defaultValue = "1") final int page,
                                @RequestParam(value = "size", defaultValue = "9") final int size) {
        productService.deleteById(id);
        return "redirect:/admin/catalog?page=" + page + "&size=" + size;
    }

    /**
     * Prepares and displays the product modification dashboard form.
     * <p>
     * Fetches the requested product to fill out structural input text properties,
     * and queries the database for all available categories to generate a dynamic
     * dropdown selector component.
     * </p>
     *
     * @param id    the distinct identity reference tracking flag of the edited item
     * @param model the structural carrier platform transferring dataset variables into UI pages
     * @return the string name targeting the template layout ("admin-edit-product")
     */
    @GetMapping("/catalog/edit")
    public String showEditForm(@RequestParam("id") final Long id, final Model model) {
        logger.info("Processing GET request to show edit form for product ID: {}", id);

        Product product = productService.getProductById(id).orElseThrow(()
                -> new IllegalArgumentException("Invalid product Id:" + id));

        List<Category> categories = categoryService.getAllCategories();

        model.addAttribute("product", product);
        model.addAttribute("categories", categories);

        return "admin-edit-product";
    }

    /**
     * Executes the persistent modification phase syncing catalog variations down into database engines.
     * <p>
     * Instead of raw entity bindings, this handler accepts separate query parameters, retrieves the
     * localized full Category object tracking state, and builds a robust updated Product entity
     * without compromising or dropping active category relationships.
     * </p>
     *
     * @param id            the physical product table identifier key index
     * @param name          the fresh textual label modification value assigned to the item
     * @param price         the updated pricing evaluation constraint parameter
     * @param stockQuantity the modification tracking count total state for storage volumes
     * @param categoryId    the underlying identity index parameter representing the newly selected Category
     * @return a secure redirect route returning operational execution loops back into main view panels
     */
    @PostMapping("/catalog/edit")
    public String saveEditedProduct(@RequestParam("id") final Long id,
                                    @RequestParam("name") final String name,
                                    @RequestParam("price") final double price,
                                    @RequestParam("stockQuantity") final Integer stockQuantity,
                                    @RequestParam("categoryId") final Integer categoryId) {
        logger.info("Processing POST form update for product ID: {}. Selected Category ID: {}", id, categoryId);

        Product existingProduct = productService.getProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + id));

        Category selectedCategory = categoryService.getCategoryById(Long.valueOf(categoryId));

        Product updatedProduct = new Product.Builder()
                .id(existingProduct.getId())
                .description(existingProduct.getDescription())
                .name(name)
                .price(price)
                .stockQuantity(stockQuantity)
                .category(selectedCategory)
                .build();
        productService.update(updatedProduct);

        logger.info("Product ID: {} successfully synced and modified within storage pools.", id);

        return "redirect:/admin/catalog";
    }
}