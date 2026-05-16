package com.gu.cafeteria.services;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.Order.Status;
import com.gu.cafeteria.patterns.observer.OrderNotifier;
import com.gu.cafeteria.patterns.strategy.PaymentStrategy;
import com.gu.cafeteria.persistence.DataStore;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

  private final Map<String, Order> orders;
  private final OrderNotifier notifier;
  private final DataStore dataStore;

  public OrderService(OrderNotifier notifier, DataStore dataStore, MenuService menuService) {
    this.notifier  = notifier;
    this.dataStore = dataStore;
    this.orders    = new LinkedHashMap<>(dataStore.loadOrders(menuService));
  }

  public void placeOrder(Order order) {
    if (order.getItems().isEmpty()) {
      throw new IllegalArgumentException("Cannot place an empty order.");
    }
    orders.put(order.getOrderId(), order);
    dataStore.saveOrder(order);
    notifier.notifyObservers(order);
  }

  public void confirmOrder(String orderId)   { transition(orderId, Status.CONFIRMED, "confirmed"); }
  public void startPreparing(String orderId) { transition(orderId, Status.PREPARING, "now being prepared"); }
  public void markReady(String orderId)      { transition(orderId, Status.READY, "ready for collection"); }
  public void completeOrder(String orderId)  { transition(orderId, Status.COMPLETED, "completed"); }

  public void cancelOrder(String orderId) {
    Order order = findOrThrow(orderId);
    if (order.getStatus() == Status.PREPARING || order.getStatus() == Status.READY) {
      throw new IllegalStateException("Cannot cancel an order already being prepared.");
    }
    transition(orderId, Status.CANCELLED, "cancelled");
  }

  public boolean processPayment(String orderId, PaymentStrategy strategy, double amount) {
    Order order = findOrThrow(orderId);
    boolean ok = strategy.processPayment(order, amount);
    if (ok) dataStore.saveAllOrders(orders);
    return ok;
  }

  public List<Order> getActiveOrders() {
    return orders.values().stream()
        .filter(o -> o.getStatus() != Status.COMPLETED && o.getStatus() != Status.CANCELLED)
        .collect(Collectors.toList());
  }

  public List<Order> getCompletedOrders() {
    return orders.values().stream()
        .filter(o -> o.getStatus() == Status.COMPLETED)
        .collect(Collectors.toList());
  }

  public List<Order> getByCustomer(String customerId) {
    return orders.values().stream()
        .filter(o -> o.getCustomerId().equals(customerId))
        .collect(Collectors.toList());
  }

  public List<Order> getAllOrders() {
    return new java.util.ArrayList<>(orders.values());
  }

  public Order findOrThrow(String orderId) {
    Order o = orders.get(orderId);
    if (o == null) throw new IllegalArgumentException("Order not found: " + orderId);
    return o;
  }

  private void transition(String orderId, Status newStatus, String label) {
    Order order = findOrThrow(orderId);
    order.setStatus(newStatus);
    dataStore.saveAllOrders(orders);
    notifier.notifyObservers(order);
  }
}
