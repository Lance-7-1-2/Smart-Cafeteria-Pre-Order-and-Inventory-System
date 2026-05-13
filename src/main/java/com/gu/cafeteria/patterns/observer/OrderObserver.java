package com.gu.cafeteria.patterns.observer;

import com.gu.cafeteria.models.Order;

/**
 * DESIGN PATTERN — OBSERVER (Subject side: interface for observers)
 *
 * <p>Any component that needs to react to order-status changes implements this
 * interface. The subject ({@link OrderNotifier}) calls {@code onOrderUpdate}
 * whenever an order transitions, keeping all listeners automatically in sync
 * without tight coupling.
 */
public interface OrderObserver {
  void onOrderUpdate(Order order);
}
