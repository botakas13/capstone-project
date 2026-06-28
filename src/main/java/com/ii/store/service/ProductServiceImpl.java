package com.ii.store.service;

import com.ii.store.dao.ProductDao;
import com.ii.store.model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Production implementation of the {@link ProductService} handling pagination math,
 * validation boundaries, and underlying data access routing.
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);
    private final ProductDao productDao;

    /**
     * Injects the low-level plain JDBC product data access object.
     */
    public ProductServiceImpl(final ProductDao productDao) {
        this.productDao = productDao;
    }

    /**
     * Calculates offset boundaries and fetches a targeted slice of the catalog.
     */
    @Override
    public List<Product> getCatalogPage(final int page, final int size) {
        // Защита от некорректного ввода (минимальная страница — первая)
        final int validatedPage = (page < 1) ? 1 : page;

        // Формула пагинации для JDBC (OFFSET = (page - 1) * LIMIT)
        int offset = (validatedPage - 1) * size;

        logger.debug("Fetching catalog items for page: {}, size: {}, offset: {}", page, size, offset);
        return productDao.findPaginated(offset, size);
    }

    /**
     * Retrieves total rows count and computes the maximum available pages.
     */
    @Override
    public int getTotalPages(final int size) {
        final int validatedSize = (size < 1) ? 9 : size;

        int totalRows = productDao.getTotalCount();

        // Округление вверх: делим общее количество на размер страницы
        int totalPages = (int) Math.ceil((double) totalRows / validatedSize);

        // Возвращаем как минимум 1 страницу, даже если база данных пуста
        return totalPages == 0 ? 1 : totalPages;
    }

    /**
     * Routes lookup request directly to the safe DAO layer.
     */
    @Override
    public Optional<Product> getProductById(final Long id) {
        if (id == null || id <= 0) {
            logger.warn("Invalid product ID lookup attempted: {}", id);
            return Optional.empty();
        }
        return productDao.findById(id);
    }

    /**
     * Validates and routes a product persistence request down to the JDBC data access layer.
     * Prevents empty or null data transfers from executing raw database operations.
     *
     * @param product the transient product entity to be newly created, must not be null
     */
    @Override
    public void save(Product product) {
        if (product == null) {
            logger.warn("Attempted to save a null product structure");
            return;
        }

        logger.info("Saving new catalog product: {}", product.getName());
        productDao.save(product);

    }

    /**
     * Modifies attributes of an already stored catalog product row.
     * Guarantees safety by checking that both the product and its identifier exist.
     *
     * @param product the detached product entity containing mutated fields and a valid ID
     */
    @Override
    public void update(Product product) {
        if (product == null || product.getId() == null) {
            logger.warn("Attempted to update an invalid or unidentifiable product");
            return;
        }

        logger.info("Updating existing product attributes for ID: {}", product.getId());
        productDao.update(product);
    }

    /**
     * Commands the data access layer to remove a product record based on its unique identity.
     * Filters out unsafe, zero, or negative identity values before processing.
     *
     * @param id the unique primary key identifier of the product earmarked for deletion
     */
    @Override
    public void deleteById(Long id) {
        if (id == null || id <= 0) {
            logger.warn("Invalid product ID deletion attempted: {}", id);
            return;
        }

        logger.info("Deleting product record with ID: {}", id);
        productDao.delete(id);
    }
}