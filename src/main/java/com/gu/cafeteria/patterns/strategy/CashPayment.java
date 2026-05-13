package com.gu.cafeteria.patterns.strategy;

import com.gu.cafeteria.models.Order;

/** Concrete Strategy — cash payment at the cafeteria counter. */
public class CashPayment implements PaymentStrategy {

  @Override
  public boolean processPayment(Order order, double amountTendered) {
    double total = order.getTotal();
    if (amountTendered < total) {
      System.out.printf("[CASH PAYMENT]  Insufficient. Required: GHS %.2f | Provided: GHS %.2f%n",
          total, amountTendered);
      return false;
    }
    double change = amountTendered - total;
    System.out.printf("[CASH PAYMENT]  Received: GHS %.2f | Change: GHS %.2f%n",
        amountTendered, change);
    order.setPaymentMethod(getMethodName());
    order.setPaid(true);
    return true;
  }

  @Override
  public String getMethodName() { return "Cash"; }
}
