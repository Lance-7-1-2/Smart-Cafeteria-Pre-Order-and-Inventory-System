package com.gu.cafeteria.patterns.strategy;

import com.gu.cafeteria.models.Order;

/**
 * DESIGN PATTERN — STRATEGY
 *
 * <p>Defines the contract for all payment algorithms. Concrete strategies
 * (Cash, Mobile Money, Card) implement this interface. {@link
 * com.gu.cafeteria.services.OrderService} accepts whichever strategy is
 * injected at runtime — adding a new payment method requires zero changes
 * to existing code (Open/Closed Principle).
 */
public interface PaymentStrategy {

  /**
   * Processes payment for the given order.
   *
   * @param order          the order being paid for
   * @param amountTendered the amount the customer provides
   * @return {@code true} if payment succeeded
   */
  boolean processPayment(Order order, double amountTendered);

  /** Human-readable name for this payment method. */
  String getMethodName();
}
