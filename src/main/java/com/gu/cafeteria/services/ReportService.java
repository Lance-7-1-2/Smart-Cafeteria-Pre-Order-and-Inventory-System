package com.gu.cafeteria.services;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.SalesRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates sales reports and analytics for the finance department.
 *
 * <p>Addresses the requirement: "the finance department lacks real-time data
 * on sales and ingredient usage."
 */
public class ReportService {

  private final List<SalesRecord> ledger = new ArrayList<>();

  /** Records a completed, paid order into the sales ledger. */
  public void record(Order order) {
    if (!order.isPaid()) return;
    ledger.add(new SalesRecord(
        order.getOrderId(),
        order.getCustomerId(),
        order.getTotal(),
        order.getPaymentMethod()));
  }

  /** Prints a full sales report to standard output. */
  public void printSalesReport() {
    System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
    System.out.println("║                  GU CAFETERIA — SALES REPORT                    ║");
    System.out.println("╠══════════════════════════════════════════════════════════════════╣");
    System.out.printf("  %-20s %-15s %10s  %-20s  %s%n",
        "Order ID", "Customer", "Amount", "Payment Method", "Completed At");
    System.out.println("  ──────────────────────────────────────────────────────────────");
    ledger.forEach(r -> System.out.println("  " + r));
    System.out.println("  ──────────────────────────────────────────────────────────────");
    double total = ledger.stream().mapToDouble(SalesRecord::getAmount).sum();
    System.out.printf("  TOTAL REVENUE : GHS %.2f  |  Transactions: %d%n", total, ledger.size());

    // Revenue by payment method
    System.out.println("\n  Revenue by Payment Method:");
    Map<String, Double> byMethod = ledger.stream()
        .collect(Collectors.groupingBy(SalesRecord::getPaymentMethod,
            Collectors.summingDouble(SalesRecord::getAmount)));
    byMethod.forEach((method, amt) ->
        System.out.printf("    %-25s GHS %.2f%n", method, amt));

    System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
  }

  public double getTotalRevenue() {
    return ledger.stream().mapToDouble(SalesRecord::getAmount).sum();
  }

  public int getTransactionCount() { return ledger.size(); }
}
