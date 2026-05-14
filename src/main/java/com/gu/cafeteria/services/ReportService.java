package com.gu.cafeteria.services;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.SalesRecord;
import com.gu.cafeteria.persistence.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates sales reports and analytics for the finance department.
 *
 * <p>Every completed sale is immediately written to disk via {@link DataStore}
 * so the sales ledger persists across restarts.
 */
public class ReportService {

  private final List<SalesRecord> ledger;
  private final DataStore dataStore;

  public ReportService(DataStore dataStore) {
    this.dataStore = dataStore;
    // Load previously saved sales on startup
    this.ledger = new ArrayList<>(dataStore.loadSalesRecords());
    if (!this.ledger.isEmpty()) {
      System.out.printf("[DATASTORE] Loaded %d saved sales record(s) from disk.%n",
          this.ledger.size());
    }
  }

  /** Records a completed, paid order and persists it immediately. */
  public void record(Order order) {
    if (!order.isPaid()) return;
    SalesRecord rec = new SalesRecord(
        order.getOrderId(),
        order.getCustomerId(),
        order.getTotal(),
        order.getPaymentMethod());
    ledger.add(rec);
    dataStore.saveSalesRecord(rec);                      // persist immediately
  }

  /** Prints the full sales report to standard output. */
  public void printSalesReport() {
    if (ledger.isEmpty()) {
      System.out.println("\n  No sales recorded yet.\n");
      return;
    }
    System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
    System.out.println("║                  GU CAFETERIA — SALES REPORT                    ║");
    System.out.println("╠══════════════════════════════════════════════════════════════════╣");
    System.out.printf("  %-20s %-15s %10s  %-25s  %s%n",
        "Order ID", "Customer", "Amount", "Payment Method", "Completed At");
    System.out.println("  ──────────────────────────────────────────────────────────────");
    ledger.forEach(r -> System.out.println("  " + r));
    System.out.println("  ──────────────────────────────────────────────────────────────");
    double total = ledger.stream().mapToDouble(SalesRecord::getAmount).sum();
    System.out.printf("  TOTAL REVENUE : GHS %.2f  |  Transactions: %d%n",
        total, ledger.size());
    System.out.println("\n  Revenue by Payment Method:");
    Map<String, Double> byMethod = ledger.stream()
        .collect(Collectors.groupingBy(SalesRecord::getPaymentMethod,
            Collectors.summingDouble(SalesRecord::getAmount)));
    byMethod.forEach((method, amt) ->
        System.out.printf("    %-30s GHS %.2f%n", method, amt));
    System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
  }

  public double getTotalRevenue() {
    return ledger.stream().mapToDouble(SalesRecord::getAmount).sum();
  }

  public int getTransactionCount() { return ledger.size(); }
}
