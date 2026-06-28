package com.ii.store.service;

import com.ii.store.dao.CategoryDao;
import com.ii.store.model.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Boundary Service class coordinating business rules logic transitions
 * and delegating persistence actions down to the standard repository layout.
 */
@Service
public class CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);
    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    /**
     * Collects the complete listing collection of active categories.
     *
     * @return the total list arrays matching active persistent entities.
     */
    public List<Category> getAllCategories() {
        logger.info("Service request received to get all product categories.");
        return categoryDao.getAll();
    }

    /**
     * Targets and references a localized distinct single entity block by identity.
     *
     * @param id the core tracking search criteria variable parameter.
     * @return the resolved model data node element object, or null if missing.
     */
    public Category getCategoryById(Long id) {
        logger.info("Service request received to find category by ID: {}", id);
        if (id == null) {
            logger.error("Failed to fetch category: Provided ID parameter is null.");
            return null;
        }
        return categoryDao.getById(id);
    }

}
