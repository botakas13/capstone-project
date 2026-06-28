package com.ii.store.dao;

import com.ii.store.model.Order;

import java.util.List;

/**
 * Data Access Object (DAO) interface for managing {@link Order} entities.
 * Defines the contract for database operations related to customer orders.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface OrderDao {

    /**
     * Persists a new order along with all its containing items into the database.
     * This operation must be executed within a single transactional block.
     *
     * @param order the order entity populated with items to be saved
     * @return true if the order and all its items were successfully persisted, false otherwise
     */
    boolean save(final Order order);

    /**
     * Retrieves the complete order history for a specific customer.
     * Used by CUSTOMER role to view their personal purchase history.
     *
     * @param userId the unique identifier of the user
     * @return a list of orders belonging to the specified user, or an empty list if none found
     */
    List<Order> findByUserId(Long userId); // История для КАСТОМЕРА

    /**
     * Retrieves all orders currently registered in the system.
     * Used exclusively by ADMIN role to monitor global sales and manage statuses.
     *
     * @return a list of all orders in the database
     */
    List<Order> findAll(); // Просмотр для АДМИНА

    /**
     * Updates the processing status of an existing order.
     * Critical for simulating successful payments or processing order returns.
     *
     * @param orderId the unique identifier of the target order
     * @param status the new status string (e.g., 'PAID', 'RETURNED')
     * @return true if the status was successfully updated, false otherwise
     */
    boolean updateStatus(final Long orderId, final String status); // Для ВОЗВРАТА и оплаты

    /**
     * Extracts dense historical purchase logs matching the active customer credentials.
     * Maps fields directly into core Order and nested OrderItem entity domains via JDBC.
     *
     * @param userId the target customer account primary identity reference
     * @return a structured list containing full order headers and item rows lines
     */
    public List<Order> fetchCustomerOrderHistory(final Long userId);
    }
