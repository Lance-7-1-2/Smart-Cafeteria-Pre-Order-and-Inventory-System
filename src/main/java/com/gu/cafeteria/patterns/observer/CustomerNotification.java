package com.gu.cafeteria.patterns.observer;

import com.gu.cafeteria.models.Order;

/**
 * Concrete Observer — notifies the customer when their order status changes.
 *
 * <p>Production implementation would send an SMS or mobile push notification.
 */
public class CustomerNotification implements OrderObserver {

  @Override
  public void onOrderUpdate(Order order) {
    String msg;
    switch (order.getStatus()) {
      case CONFIRMED:  msg = "Your order has been confirmed! Preparation will begin shortly."; break;
      case PREPARING:  msg = "Our kitchen team is now preparing your order.";                  break;
      case READY:      msg = "Your order is READY — please collect at the counter!";           break;
      case CANCELLED:  msg = "Your order was cancelled. Contact the cafeteria for help.";      break;
      case COMPLETED:  msg = "Thank you! Your order is complete. Enjoy your meal!";            break;
      default:         msg = "Order status updated to: " + order.getStatus();
    }
    System.out.printf("[CUSTOMER NOTIFICATION]  Order %s (Customer: %s) — %s%n",
        order.getOrderId(), order.getCustomerId(), msg);
  }
}
