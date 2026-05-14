package com.gu.cafeteria.persistence;

import com.gu.cafeteria.models.MenuItem;
import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.Order.Status;
import com.gu.cafeteria.models.Order.Type;
import com.gu.cafeteria.models.OrderItem;
import com.gu.cafeteria.models.SalesRecord;
import com.gu.cafeteria.services.MenuService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Flat-file persistence — saves and loads orders and sales records as CSV
 * files so all data survives between application restarts.
 *
 * <p>Files written to the {@code data/} directory next to the JAR:
 * <ul>
 *   <li>{@code data/orders.csv} — one row per order, items encoded inline</li>
 *   <li>{@code data/sales.csv}  — one row per completed sale</li>
 * </ul>
 */
public class DataStore {

  private final String dataDir;
  private final String ordersFile;
  private final String salesFile;

  // Pipe separator avoids conflicts with commas in item names
  private static final String SEP       = "|";
  private static final String ITEM_SEP  = ";";
  private static final String FIELD_SEP = ":";

  /** Creates a DataStore using the default {@code data/} directory. */
  public DataStore() {
    this("data");
  }

  /** Creates a DataStore using a custom directory — useful for testing. */
  public DataStore(String dataDir) {
    this.dataDir    = dataDir;
    this.ordersFile = dataDir + "/orders.csv";
    this.salesFile  = dataDir + "/sales.csv";
    try {
      Files.createDirectories(Paths.get(dataDir));
    } catch (IOException e) {
      System.err.println("[DATASTORE] Could not create data directory: " + e.getMessage());
    }
  }

  // ── Orders ──────────────────────────────────────────────────────────────────

  /** Appends a single new order to orders.csv. */
  public void saveOrder(Order order) {
    try (PrintWriter pw = new PrintWriter(new FileWriter(ordersFile, true))) {
      pw.println(orderToCsv(order));
    } catch (IOException e) {
      System.err.println("[DATASTORE] Failed to save order: " + e.getMessage());
    }
  }

  /** Rewrites orders.csv with the full current order map (called on status/payment change). */
  public void saveAllOrders(Map<String, Order> orders) {
    try (PrintWriter pw = new PrintWriter(new FileWriter(ordersFile, false))) {
      for (Order o : orders.values()) {
        pw.println(orderToCsv(o));
      }
    } catch (IOException e) {
      System.err.println("[DATASTORE] Failed to rewrite orders: " + e.getMessage());
    }
  }

  /** Loads all orders from orders.csv into a map keyed by orderId. */
  public Map<String, Order> loadOrders(MenuService menuService) {
    Map<String, Order> map = new LinkedHashMap<>();
    File f = new File(ordersFile);
    if (!f.exists()) return map;
    try (BufferedReader br = new BufferedReader(new FileReader(f))) {
      String line;
      while ((line = br.readLine()) != null) {
        line = line.trim();
        if (line.isEmpty()) continue;
        Order o = csvToOrder(line, menuService);
        if (o != null) map.put(o.getOrderId(), o);
      }
    } catch (IOException e) {
      System.err.println("[DATASTORE] Failed to load orders: " + e.getMessage());
    }
    return map;
  }

  // ── Sales ───────────────────────────────────────────────────────────────────

  /** Appends a single sales record to sales.csv. */
  public void saveSalesRecord(SalesRecord record) {
    try (PrintWriter pw = new PrintWriter(new FileWriter(salesFile, true))) {
      pw.println(record.getOrderId() + SEP
          + record.getCustomerId() + SEP
          + record.getAmount() + SEP
          + record.getPaymentMethod());
    } catch (IOException e) {
      System.err.println("[DATASTORE] Failed to save sales record: " + e.getMessage());
    }
  }

  /** Loads all sales records from sales.csv. */
  public List<SalesRecord> loadSalesRecords() {
    List<SalesRecord> list = new ArrayList<>();
    File f = new File(salesFile);
    if (!f.exists()) return list;
    try (BufferedReader br = new BufferedReader(new FileReader(f))) {
      String line;
      while ((line = br.readLine()) != null) {
        line = line.trim();
        if (line.isEmpty()) continue;
        String[] p = line.split("\\" + SEP, -1);
        if (p.length < 4) continue;
        list.add(new SalesRecord(p[0], p[1], Double.parseDouble(p[2]), p[3]));
      }
    } catch (IOException e) {
      System.err.println("[DATASTORE] Failed to load sales records: " + e.getMessage());
    }
    return list;
  }

  // ── CSV helpers ─────────────────────────────────────────────────────────────

  /**
   * Serialises an Order to one CSV line.
   * Format: orderId|customerId|type|status|paid|paymentMethod|itemId:qty;itemId:qty...
   */
  private String orderToCsv(Order order) {
    StringBuilder items = new StringBuilder();
    for (OrderItem oi : order.getItems()) {
      if (items.length() > 0) items.append(ITEM_SEP);
      items.append(oi.getMenuItem().getId())
           .append(FIELD_SEP)
           .append(oi.getQuantity());
    }
    return order.getOrderId() + SEP
        + order.getCustomerId() + SEP
        + order.getType() + SEP
        + order.getStatus() + SEP
        + order.isPaid() + SEP
        + (order.getPaymentMethod() != null ? order.getPaymentMethod() : "") + SEP
        + items;
  }

  /** Deserialises one CSV line back into an Order. Returns null on any parse error. */
  private Order csvToOrder(String line, MenuService menuService) {
    try {
      String[] p = line.split("\\" + SEP, -1);
      if (p.length < 7) return null;

      Order order = new Order(p[0], p[1], Type.valueOf(p[2]));
      order.setStatus(Status.valueOf(p[3]));
      order.setPaid(Boolean.parseBoolean(p[4]));
      order.setPaymentMethod(p[5].isEmpty() ? null : p[5]);

      if (!p[6].isEmpty()) {
        for (String token : p[6].split(ITEM_SEP)) {
          String[] parts = token.split(FIELD_SEP);
          if (parts.length < 2) continue;
          MenuItem mi = menuService.getById(parts[0]);
          if (mi == null) continue;
          order.addItem(new OrderItem(mi, Integer.parseInt(parts[1])));
        }
      }
      return order;
    } catch (Exception e) {
      System.err.println("[DATASTORE] Skipping malformed line: " + line);
      return null;
    }
  }
}
