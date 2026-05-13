package com.gu.cafeteria.patterns.singleton;

import com.gu.cafeteria.models.InventoryItem;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DESIGN PATTERN — SINGLETON
 *
 * <p>Guarantees exactly ONE shared inventory state across the entire application.
 * Multiple instances would cause stock inconsistencies (e.g., two threads each
 * believing there are 10 kg of rice when only 10 kg total exist).
 *
 * <p>Thread-safe via double-checked locking with a {@code volatile} field.
 */
public final class InventoryManager {

  private static volatile InventoryManager instance;

  private final Map<String, InventoryItem> stock = new HashMap<>();

  /** Private constructor — external instantiation is forbidden. */
  private InventoryManager() {
    seedStock();
  }

  /** Returns the sole instance, creating it on first call. */
  public static InventoryManager getInstance() {
    if (instance == null) {
      synchronized (InventoryManager.class) {
        if (instance == null) {
          instance = new InventoryManager();
        }
      }
    }
    return instance;
  }

  // ── Seed data — realistic GU cafeteria starting stock ──────────────────────

  private void seedStock() {
    add(new InventoryItem("I001", "Rice",          "kg",      80.0, 15.0));
    add(new InventoryItem("I002", "Beans",         "kg",      60.0, 10.0));
    add(new InventoryItem("I003", "Cooking Oil",   "litres",  25.0,  5.0));
    add(new InventoryItem("I004", "Chicken",       "kg",      40.0,  8.0));
    add(new InventoryItem("I005", "Beef",          "kg",      30.0,  6.0));
    add(new InventoryItem("I006", "Maize Flour",   "kg",      35.0,  8.0));
    add(new InventoryItem("I007", "Bread Loaves",  "loaves",  50.0, 10.0));
    add(new InventoryItem("I008", "Eggs",          "pieces", 200.0, 30.0));
    add(new InventoryItem("I009", "Milk",          "litres",  20.0,  4.0));
    add(new InventoryItem("I010", "Bottled Water", "bottles",300.0, 40.0));
    add(new InventoryItem("I011", "Soft Drinks",   "bottles",150.0, 20.0));
    add(new InventoryItem("I012", "Tomatoes",      "kg",      15.0,  3.0));
  }

  // ── Public API ──────────────────────────────────────────────────────────────

  public void add(InventoryItem item)          { stock.put(item.getItemId(), item); }
  public InventoryItem get(String itemId)      { return stock.get(itemId);          }
  public Collection<InventoryItem> getAll()    { return stock.values();             }

  public List<InventoryItem> getLowStockItems() {
    return stock.values().stream()
        .filter(InventoryItem::isLowStock)
        .collect(Collectors.toList());
  }

  public void printReport() {
    System.out.println("\n╔══════════════════════════════════════════════════════════╗");
    System.out.println("║              GU CAFETERIA — INVENTORY REPORT             ║");
    System.out.println("╠══════════════════════════════════════════════════════════╣");
    System.out.printf("  %-22s %7s %-8s  %s%n", "Item", "Qty", "Unit", "Status");
    System.out.println("  ──────────────────────────────────────────────────────");
    stock.values().forEach(i -> System.out.println("  " + i));
    System.out.println("╚══════════════════════════════════════════════════════════╝\n");
  }
}
