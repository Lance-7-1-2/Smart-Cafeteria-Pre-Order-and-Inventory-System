package com.gu.cafeteria.patterns.observer;

import com.gu.cafeteria.models.Order;
import java.util.ArrayList;
import java.util.List;

/**
 * DESIGN PATTERN — OBSERVER (Concrete Subject)
 *
 * <p>Maintains a list of {@link OrderObserver}s and broadcasts every order
 * status change to all of them. New channels (SMS, email, push notification)
 * can be added at runtime without modifying this class — Open/Closed Principle.
 */
public class OrderNotifier {

  private final List<OrderObserver> observers = new ArrayList<>();

  public void addObserver(OrderObserver o)    { observers.add(o);    }
  public void removeObserver(OrderObserver o) { observers.remove(o); }

  /** Broadcasts the updated order to every registered observer. */
  public void notifyObservers(Order order) {
    for (OrderObserver o : observers) {
      o.onOrderUpdate(order);
    }
  }
}
