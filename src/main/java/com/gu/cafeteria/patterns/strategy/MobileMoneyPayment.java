package com.gu.cafeteria.patterns.strategy;

import com.gu.cafeteria.models.Order;

/**
 * Concrete Strategy — Mobile Money payment (MTN MoMo / Vodafone Cash).
 *
 * <p>Production implementation would call the payment gateway API.
 * The prototype simulates the transaction flow with console output.
 */
public class MobileMoneyPayment implements PaymentStrategy {

  private final String phoneNumber;

  public MobileMoneyPayment(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }

  @Override
  public boolean processPayment(Order order, double amountTendered) {
    System.out.printf("[MOBILE MONEY]  Initiating GHS %.2f payment from %s to GU Cafeteria...%n",
        order.getTotal(), phoneNumber);
    System.out.println("[MOBILE MONEY]  Awaiting customer approval on handset...");
    System.out.printf("[MOBILE MONEY]  APPROVED. TXN-ID: TXN-%s%n", order.getOrderId());
    order.setPaymentMethod(getMethodName() + " (" + phoneNumber + ")");
    order.setPaid(true);
    return true;
  }

  @Override
  public String getMethodName() { return "Mobile Money"; }
}
