package com.gu.cafeteria.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable record of a completed sale — used by the reporting module.
 */
public class SalesRecord {

  private static final DateTimeFormatter FMT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final String        orderId;
  private final String        customerId;
  private final double        amount;
  private final String        paymentMethod;
  private final LocalDateTime completedAt;

  public SalesRecord(String orderId, String customerId,
      double amount, String paymentMethod) {
    this.orderId       = orderId;
    this.customerId    = customerId;
    this.amount        = amount;
    this.paymentMethod = paymentMethod;
    this.completedAt   = LocalDateTime.now();
  }

  public String        getOrderId()       { return orderId;       }
  public String        getCustomerId()    { return customerId;    }
  public double        getAmount()        { return amount;        }
  public String        getPaymentMethod() { return paymentMethod; }
  public LocalDateTime getCompletedAt()   { return completedAt;   }

  @Override
  public String toString() {
    return String.format("%-20s %-15s GHS %8.2f  %-20s  %s",
        orderId, customerId, amount, paymentMethod, completedAt.format(FMT));
  }
}
