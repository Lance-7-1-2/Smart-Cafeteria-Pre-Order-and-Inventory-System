package com.gu.cafeteria.models;

/**
 * A raw ingredient or stock item tracked in the cafeteria inventory.
 *
 * <p>A low-stock alert fires when {@code quantity <= reorderLevel}.
 */
public class InventoryItem {

  private final String itemId;
  private final String name;
  private final String unit;          // "kg", "litres", "pieces", "loaves"
  private double quantity;
  private double reorderLevel;

  public InventoryItem(String itemId, String name, String unit,
      double quantity, double reorderLevel) {
    this.itemId       = itemId;
    this.name         = name;
    this.unit         = unit;
    this.quantity     = quantity;
    this.reorderLevel = reorderLevel;
  }

  /** Deducts stock; throws if insufficient. */
  public void consume(double amount) {
    if (amount > quantity) {
      throw new IllegalStateException(
          "Insufficient stock for '" + name + "': need " + amount
          + " but only " + quantity + " " + unit + " available.");
    }
    quantity -= amount;
  }

  /** Adds stock on supplier delivery. */
  public void restock(double amount) { quantity += amount; }

  public boolean isLowStock() { return quantity <= reorderLevel; }

  public String getItemId()        { return itemId;       }
  public String getName()          { return name;         }
  public String getUnit()          { return unit;         }
  public double getQuantity()      { return quantity;     }
  public double getReorderLevel()  { return reorderLevel; }
  public void   setReorderLevel(double level) { this.reorderLevel = level; }

  @Override
  public String toString() {
    return String.format("%-22s %7.1f %-8s (reorder ≤ %.1f) %s",
        name, quantity, unit, reorderLevel,
        isLowStock() ? " *** LOW STOCK ***" : "");
  }
}
