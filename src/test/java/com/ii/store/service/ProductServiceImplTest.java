package com.ii.store.service;

import com.ii.store.dao.ProductDao;
import com.ii.store.exception.ProductNotFoundException;
import com.ii.store.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying behavioral workflows and boundary validation constraints
 * implemented inside the ProductServiceImpl orchestration layer.
 */
@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductDao productDao;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product sampleProduct;

    /**
     * Initializes default shared test fixture infrastructure before executing each test case.
     */
    @BeforeEach
    void setUp() {
        sampleProduct = new Product();
        sampleProduct.setId(10L);
        sampleProduct.setName("Laptop");
    }

    /**
     * Verifies that the service calculates correct query offset parameters and routes
     * paginated fetching down to the database infrastructure seamlessly.
     */
    @Test
    @DisplayName("getCatalogPage: Should calculate correct offset and return paginated list")
    public void shouldReturnCorrectCatalogPage() {
        List<Product> products = Arrays.asList(sampleProduct);

        when(productDao.findPaginated(5, 5)).thenReturn(products);

        List<Product> result = productService.getCatalogPage(2, 5);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(productDao, times(1)).findPaginated(5, 5);
    }

    /**
     * Verifies that the service defaults back to the first catalog page boundaries
     * if client parameters process unmapped zero or negative values.
     */
    @Test
    @DisplayName("getCatalogPage: Should fallback to page 1 when page parameter is negative")
    public void shouldFallbackToPageOneWhenPageIsInvalid() {
        when(productDao.findPaginated(0, 5)).thenReturn(Collections.emptyList());

        productService.getCatalogPage(0, 5);

        verify(productDao, times(1)).findPaginated(0, 5);
    }

    /**
     * Verifies that the service computes the mathematical ceiling maximum page boundaries
     * accurately based on simulated raw database record tracking counts.
     */
    @Test
    @DisplayName("getTotalPages: Should calculate total pages correctly using ceiling math")
    public void shouldCalculateTotalPages() {
        when(productDao.getTotalCount()).thenReturn(10);

        int totalPages = productService.getTotalPages(3);

        assertEquals(4, totalPages, "10 / 3 with ceiling should be 4 pages");
    }

    /**
     * Verifies that the calculation logic returns a minimum fallback boundary of one page
     * if the targeted persistence layers contain absent row counts.
     */
    @Test
    @DisplayName("getTotalPages: Should return at least 1 page if total count is zero")
    public void shouldReturnOnePageWhenTotalCountIsZero() {
        when(productDao.getTotalCount()).thenReturn(0);

        int totalPages = productService.getTotalPages(5);

        assertEquals(1, totalPages, "Should return 1 page fallback when no rows exist");
    }

    /**
     * Verifies that the service successfully resolves a matching product optional wrapper
     * if searching criteria provides valid positive data identifier keys.
     */
    @Test
    @DisplayName("getProductById: Should return product optional when valid ID is provided")
    public void shouldReturnProductWhenIdIsValid() {
        when(productDao.findById(10L)).thenReturn(Optional.of(sampleProduct));

        Optional<Product> result = productService.getProductById(10L);

        assertTrue(result.isPresent());
        assertEquals("Laptop", result.get().getName());
    }

    /**
     * Verifies that unsafe search parameters like null or zero trigger defensive boundary executions
     * throwing the expected internal custom exception.
     */
    @Test
    @DisplayName("getProductById: Should throw ProductNotFoundException when ID is null or negative")
    public void shouldThrowExceptionWhenGetIdIsInvalid() {
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(null));
        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(0L));
    }

    /**
     * Verifies successful product registration workflows by tracking execution routing
     * downwards into underlying data access management objects.
     */
    @Test
    @DisplayName("save: Should invoke DAO layer when product structure is valid")
    public void shouldSaveProductSuccessfully() {
        productService.save(sampleProduct);

        verify(productDao, times(1)).save(sampleProduct);
    }

    /**
     * Verifies exception handling constraints if data mutation entrypoints intercept
     * unidentifiable structural representations containing null product references.
     */
    @Test
    @DisplayName("save: Should throw ProductNotFoundException when product structure is null")
    public void shouldThrowExceptionWhenSavingNullProduct() {
        assertThrows(ProductNotFoundException.class, () -> productService.save(null));
    }

    /**
     * Verifies that modification commands execute routing pathways down to underlying adapters
     * if targets supply existing non-null unique primary key entries.
     */
    @Test
    @DisplayName("update: Should invoke DAO update when product and its identity exist")
    public void shouldUpdateProductSuccessfully() {
        productService.update(sampleProduct);

        verify(productDao, times(1)).update(sampleProduct);
    }

    /**
     * Verifies that data updating actions abort processing immediately and report errors
     * if parameters process missing instances or detached structures containing unassigned keys.
     */
    @Test
    @DisplayName("update: Should throw ProductNotFoundException when product or its ID is missing")
    public void shouldThrowExceptionWhenUpdatingInvalidProduct() {
        assertThrows(ProductNotFoundException.class, () -> productService.update(null));

        Product productWithoutId = new Product();
        assertThrows(ProductNotFoundException.class, () -> productService.update(productWithoutId));
    }

    /**
     * Verifies database record dropping pipelines pass parameters smoothly down to operational layers
     * when processing requests matching active identifier schemas.
     */
    @Test
    @DisplayName("deleteById: Should command DAO deletion when identity is positive")
    public void shouldDeleteProductSuccessfully() {
        productService.deleteById(10L);

        verify(productDao, times(1)).delete(10L);
    }

    /**
     * Verifies that destructive data actions fail immediately with clear defensive responses
     * if the incoming request identity payload points to negative bounds or null fields.
     */
    @Test
    @DisplayName("deleteById: Should throw ProductNotFoundException when target identity is unsafe")
    public void shouldThrowExceptionWhenIdIsInvalidForDeletion() {
        assertThrows(ProductNotFoundException.class, () -> productService.deleteById(null));
        assertThrows(ProductNotFoundException.class, () -> productService.deleteById(-5L));
    }

}
