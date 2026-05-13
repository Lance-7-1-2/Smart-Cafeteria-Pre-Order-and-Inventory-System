package com.gu.cafeteria.patterns.factory;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.Order.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DESIGN PATTERN — FACTORY METHOD
 *
 * <p>Centralises {@link Order} construction so that:
 * <ul>
 *   <li>Order IDs are generated consistently and are never duplicated.</li>
 *   <li>Callers never invoke {@code new Order(...)} directly — they ask the
 *       factory, keeping ID-generation logic in one place.</li>
 *   <li>New order types (e.g., CATERING, BULK) can be added by adding a new
 *       factory method without touching existing code.</li>
 * </ul>
 *
 * <p>ID format: {@code TYPE-YYYYMMDD-SEQ}  e.g. {@code DI-20250601-1001}
 */
public final class OrderFactory {

  private static final AtomicInteger SEQ = new AtomicInteger(1000);
  private static final DateTimeFormatter DATE_FMT =
      DateTimeFormatter.ofPattern("yyyyMMdd");

  private OrderFactory() {}

  public static Order createDineInOrder(String customerId) {
    return build(customerId, Type.DINE_IN, "DI");
  }

  public static Order createTakeawayOrder(String customerId) {
    return build(customerId, Type.TAKEAWAY, "TA");
  }

  public static Order createOnlineOrder(String customerId) {
    return build(customerId, Type.ONLINE, "ON");
  }

  private static Order build(String customerId, Type type, String prefix) {
    String id = prefix + "-" + LocalDateTime.now().format(DATE_FMT)
                + "-" + SEQ.getAndIncrement();
    System.out.printf("[ORDER FACTORY]  Created %s order %s for customer %s%n",
        type, id, customerId);
    return new Order(id, customerId, type);
  }
}
