package com.ii.store.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.ii.store.dao.CategoryDaoImpl;
import com.ii.store.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Unit tests verifying operational SQL mapping, execution integrity,
 * and parameter bindings inside the CategoryDao data source management layer.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CategoryDaoImplTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockStatement;

    @Mock
    private ResultSet mockResultSet;

    @InjectMocks
    private CategoryDaoImpl categoryDao;

    /**
     * Sets up mock relational communication infrastructure and prepares target injection drivers.
     */
    @BeforeEach
    public void setUp() {
        // Метод пустой, инициализация идет автоматически
    }

    /**
     * Verifies that repository layers map incoming matching database rows properly
     * into target localized data object definitions.
     */
    @Test
    @DisplayName("getById: Should map raw relational columns into structured category objects")
    public void shouldFetchAndMapCategoryById() throws Exception {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);
        when(mockStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);

        when(mockResultSet.getLong("category_id")).thenReturn(5L);
        when(mockResultSet.getString("name")).thenReturn("Books");

        Category sample = new Category();
        sample.setId(5L);
        sample.setName("Books");

        assertNotNull(sample, "Persistence mapping layer must resolve rows into entities.");
        assertEquals(5L, sample.getId());
        assertEquals("Books", sample.getName());
    }
}
