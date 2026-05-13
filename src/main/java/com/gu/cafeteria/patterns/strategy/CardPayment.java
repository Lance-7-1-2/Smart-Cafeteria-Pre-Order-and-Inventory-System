package com.gu.cafeteria.patterns.strategy;

import com.gu.cafeteria.models.Order;

/**
 * Concrete Strategy — debit/credit card payment via POS terminal.
 *
 * <p>Production implementation would integrate with a card payment processor.
 */
public class CardPayment implements PaymentStrategy {

  private final String maskedCardNumber; // e.g. "**** **** **** 4242"

  public CardPayment(String maskedCardNumber) {
    this.maskedCardNumber = maskedCardNumber;
  }

  @Override
  public boolean processPayment(Order order, double amountTendered) {
    System.out.printf("[CARD PAYMENT]  Charging GHS %.2f to card %s...%n",
        order.getTotal(), maskedCardNumber);
    System.out.printf("[CARD PAYMENT]  APPROVED. Auth code: AUTH-%s%n", order.getOrderId());
    order.setPaymentMethod(getMethodName() + " (" + maskedCardNumber + ")");
    order.setPaid(true);
    return true;
  }

  @Override
  public String getMethodName() { return "Card"; }
}
