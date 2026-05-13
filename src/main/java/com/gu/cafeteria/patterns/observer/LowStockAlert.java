package com.gu.cafeteria.patterns.observer;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.patterns.singleton.InventoryManager;

/**
 * Concrete Observer — checks inventory after every completed order and
 * alerts the kitchen manager if any ingredient falls below its reorder level.
 */
public class LowStockAlert implements OrderObserver {

  @Override
  public void onOrderUpdate(Order order) {
    if (order.getStatus() != com.gu.cafeteria.models.Order.Status.COMPLETED) return;
    InventoryManager.getInstance().getLowStockItems().forEach(item ->
        System.out.printf("[LOW STOCK ALERT]  %-22s — only %.1f %s remaining (reorder at %.1f)%n",
            item.getName(), item.getQuantity(), item.getUnit(), item.getReorderLevel()));
  }
}
