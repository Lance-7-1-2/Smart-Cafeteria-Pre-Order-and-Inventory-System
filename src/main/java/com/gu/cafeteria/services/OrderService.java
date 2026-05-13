package com.gu.cafeteria.services;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.Order.Status;
import com.gu.cafeteria.patterns.observer.OrderNotifier;
import com.gu.cafeteria.patterns.strategy.PaymentStrategy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Core service that orchestrates the full order lifecycle.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Persisting orders in memory (database in production).</li>
 *   <li>Transitioning order statuses and notifying observers via {@link OrderNotifier}.</li>
 *   <li>Delegating payment to the injected {@link PaymentStrategy}.</li>
 * </ul>
 */
public class OrderService {

  private final Map<String, Order> orders = new HashMap<>();
  private final OrderNotifier notifier;

  public OrderService(OrderNotifier notifier) {
    this.notifier = notifier;
  }

  // ── Order lifecycle ─────────────────────────────────────────────────────────

  public void placeOrder(Order order) {
    if (order.getItems().isEmpty()) {
      throw new IllegalArgumentException("Cannot place an empty order.");
    }
    orders.put(order.getOrderId(), order);
    System.out.printf("[ORDER SERVICE]  Order %s placed.%n", order.getOrderId());
    notifier.notifyObservers(order);
  }

  public void confirmOrder(String orderId) {
    transition(orderId, Status.CONFIRMED, "confirmed");
  }

  public void startPreparing(String orderId) {
    transition(orderId, Status.PREPARING, "now being prepared");
  }

  public void markReady(String orderId) {
    transition(orderId, Status.READY, "ready for collection");
  }

  public void completeOrder(String orderId) {
    transition(orderId, Status.COMPLETED, "completed");
  }

  public void cancelOrder(String orderId) {
    Order order = findOrThrow(orderId);
    if (order.getStatus() == Status.PREPARING || order.getStatus() == Status.READY) {
      throw new IllegalStateException("Cannot cancel an order already being prepared.");
    }
    transition(orderId, Status.CANCELLED, "cancelled");
  }

  // ── Payment ─────────────────────────────────────────────────────────────────

  public boolean processPayment(String orderId, PaymentStrategy strategy, double amount) {
    Order order = findOrThrow(orderId);
    boolean ok = strategy.processPayment(order, amount);
    if (ok) {
      System.out.printf("[ORDER SERVICE]  Payment OK for order %s via %s.%n",
          orderId, strategy.getMethodName());
    }
    return ok;
  }

  // ── Queries ─────────────────────────────────────────────────────────────────

  public List<Order> getByCustomer(String customerId) {
    return orders.values().stream()
        .filter(o -> o.getCustomerId().equals(customerId))
        .collect(Collectors.toList());
  }

  public List<Order> getActiveOrders() {
    return orders.values().stream()
        .filter(o -> o.getStatus() != Status.COMPLETED
                  && o.getStatus() != Status.CANCELLED)
        .collect(Collectors.toList());
  }

  public List<Order> getCompletedOrders() {
    return orders.values().stream()
        .filter(o -> o.getStatus() == Status.COMPLETED)
        .collect(Collectors.toList());
  }

  public Order findOrThrow(String orderId) {
    Order o = orders.get(orderId);
    if (o == null) throw new IllegalArgumentException("Order not found: " + orderId);
    return o;
  }

  // ── Helper ──────────────────────────────────────────────────────────────────

  private void transition(String orderId, Status newStatus, String label) {
    Order order = findOrThrow(orderId);
    order.setStatus(newStatus);
    System.out.printf("[ORDER SERVICE]  Order %s %s.%n", orderId, label);
    notifier.notifyObservers(order);
  }
}
