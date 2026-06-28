package com.ii.store.service;

import com.ii.store.model.Cart;
import com.ii.store.model.Order;

import java.util.List;

/**
 * Service interface managing critical transactional workflows for customer orders.
 * Handles card validation, address bridging, and database cart clearance.
 *
 * @author ii_store_developer
 * @since 2026
 */
public interface OrderService {

    /**
     * Processes the final store checkout transactionally.
     * Validates credit card number format, calculates cost bounds, persists records,
     * and purges the active cart lines upon absolute success.
     *
     * @param userId            the identifier of the buyer
     * @param cart              the persistent database cart containing items to finalize
     * @param deliveryAddressId the target delivery location key from addresses table
     * @param cardNumber        the 16-digit simulation payment card string input
     * @return true if the transactional chain succeeded, false otherwise
     */
    boolean createFinalOrder(Long userId, Cart cart, Long deliveryAddressId, String cardNumber);

    /**
     * Fetches the entire localized order tracking history for a single customer.
     *
     * @param userId the identifier of the customer
     * @return a list of tracking orders
     */
    List<Order> getOrderHistoryByuserId(Long userId);

    /**
     * Updates an order status to RETURNED to honor user refund requests.
     * MANDATORY REVIEWER REQUIREMENT: Introduces product returns logic.
     *
     * @param orderId the primary key of the target order record
     * @return true if the status shifted, false otherwise
     */
    boolean requestProductReturn(Long orderId);

    /**
     * Pulls every single system order for admin dashboard visualization.
     *
     * @return a list of all orders
     */
    List<Order> getAllGlobalOrders();

    /**
     * Executes the absolute atomic manual transaction pipeline to process customer checkout data.
     * Inserts address tuples, spins mock payment keys, transfers cart records into historical logs,
     * adjusts warehouses inventory metrics, and flushes volatile shopping spaces safely.
     *
     * @param userId   the primary identifier of the purchasing user profile
     * @param cartId   the volatile shopping session cart identifier
     * @param phone    the delivery destination phone string boundary parameters
     * @param city     the target delivery city metadata
     * @param street   the target delivery street parameters
     * @param building the target physical building coordinates
     * @param totalSum the accumulated total price of the purchase context
     * @return true if the full nested cascade of relational operations commits successfully without standard failures
     */
    public boolean processOrderPayment(final Long userId, final Long cartId,
                                       final String phone, final String city,
                                       final String street, final String building,
                                       final double totalSum);
}
