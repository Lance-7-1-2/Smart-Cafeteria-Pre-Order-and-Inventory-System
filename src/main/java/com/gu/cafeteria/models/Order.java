package com.gu.cafeteria.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a customer pre-order.
 *
 * <p>Lifecycle: PENDING → CONFIRMED → PREPARING → READY → COMPLETED
 *                                                        ↘ CANCELLED
 */
public class Order {

  public enum Status {
    PENDING, CONFIRMED, PREPARING, READY, COMPLETED, CANCELLED
  }

  public enum Type {
    DINE_IN, TAKEAWAY, ONLINE
  }

  private static final DateTimeFormatter FMT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final String        orderId;
  private final String        customerId;
  private final Type          type;
  private final LocalDateTime placedAt;
  private final List<OrderItem> items;
  private Status status;
  private String paymentMethod;
  private boolean paid;

  public Order(String orderId, String customerId, Type type) {
    this.orderId     = orderId;
    this.customerId  = customerId;
    this.type        = type;
    this.placedAt    = LocalDateTime.now();
    this.items       = new ArrayList<>();
    this.status      = Status.PENDING;
    this.paid        = false;
  }

  public void addItem(OrderItem item) { items.add(item); }

  public double getTotal() {
    return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
  }

  public List<OrderItem> getItems()       { return Collections.unmodifiableList(items); }
  public String          getOrderId()     { return orderId;     }
  public String          getCustomerId()  { return customerId;  }
  public Type            getType()        { return type;        }
  public LocalDateTime   getPlacedAt()    { return placedAt;    }
  public Status          getStatus()      { return status;      }
  public String          getPaymentMethod(){ return paymentMethod; }
  public boolean         isPaid()         { return paid;        }

  public void setStatus(Status status)              { this.status        = status;        }
  public void setPaymentMethod(String method)       { this.paymentMethod = method;        }
  public void setPaid(boolean paid)                 { this.paid          = paid;          }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("╔══════════════════════════════════════════════╗\n");
    sb.append(String.format("  Order ID  : %s%n", orderId));
    sb.append(String.format("  Customer  : %s%n", customerId));
    sb.append(String.format("  Type      : %s%n", type));
    sb.append(String.format("  Placed At : %s%n", placedAt.format(FMT)));
    sb.append(String.format("  Status    : %s%n", status));
    sb.append("  ──────────────────────────────────────────\n");
    items.forEach(i -> sb.append(i).append("\n"));
    sb.append("  ──────────────────────────────────────────\n");
    sb.append(String.format("  TOTAL     : GHS %.2f%n", getTotal()));
    sb.append(String.format("  Payment   : %s (%s)%n",
        paymentMethod != null ? paymentMethod : "N/A",
        paid ? "PAID" : "UNPAID"));
    sb.append("╚══════════════════════════════════════════════╝\n");
    return sb.toString();
  }
}
