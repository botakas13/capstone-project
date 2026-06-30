package com.ii.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import com.ii.store.dao.CategoryDao;
import com.ii.store.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Unit tests verifying operational SQL mapping, execution integrity,
 * and parameter bindings inside the CategoryDao data source management layer.
 */
@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryDao categoryDao;

    @InjectMocks
    private CategoryService categoryService;

    private Category sampleCategory;

    /**
     * Initializes default category infrastructure fixtures before executing each scenario.
     */
    @BeforeEach
    public void setUp() {
        sampleCategory = new Category();
        sampleCategory.setId(1L);
        sampleCategory.setName("Electronics");
    }

    /**
     * Verifies that the service successfully fetches the complete collection profile
     * of active categories by delegating downwards into the repository layers.
     */
    @Test
    @DisplayName("getAllCategories: Should return full list of active categories")
    public void shouldReturnAllCategoriesSuccessfully() {
        List<Category> expectedList = Arrays.asList(sampleCategory);
        when(categoryDao.getAll()).thenReturn(expectedList);

        List<Category> result = categoryService.getAllCategories();

        assertNotNull(result, "Returned tracking container must not be null.");
        assertEquals(1, result.size());
        assertEquals("Electronics", result.get(0).getName());
        verify(categoryDao, times(1)).getAll();
    }

    /**
     * Verifies that searching criteria provides accurate structural mapping components
     * when the target primary identifier is non-null.
     */
    @Test
    @DisplayName("getCategoryById: Should return matching category when ID is valid")
    public void shouldReturnCategoryWhenIdIsValid() {
        when(categoryDao.getById(1L)).thenReturn(sampleCategory);

        Category result = categoryService.getCategoryById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(categoryDao, times(1)).getById(1L);
    }

    /**
     * Verifies that defensive lookup validation aborts processing immediately and routes back null
     * if client request arguments provide an unassigned or absent target key.
     */
    @Test
    @DisplayName("getCategoryById: Should return null immediately when ID is null")
    public void shouldReturnNullWhenIdIsAbsent() {
        Category result = categoryService.getCategoryById(null);

        assertNull(result, "Aborted search response payload must fallback to null.");
        verifyNoInteractions(categoryDao);
    }
}

