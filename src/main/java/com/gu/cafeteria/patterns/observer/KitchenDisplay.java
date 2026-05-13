package com.gu.cafeteria.patterns.observer;

import com.gu.cafeteria.models.Order;

/**
 * Concrete Observer — simulates the kitchen display screen.
 *
 * <p>In production this would push updates to a real-time kitchen dashboard.
 * The prototype writes to standard output to demonstrate the Observer pattern.
 */
public class KitchenDisplay implements OrderObserver {

  @Override
  public void onOrderUpdate(Order order) {
    System.out.printf(
        "[KITCHEN DISPLAY]  Order %-22s → %-12s | Items: %d | Total: GHS %.2f%n",
        order.getOrderId(), order.getStatus(),
        order.getItems().size(), order.getTotal());
  }
}
