package com.gu.cafeteria.models;

/**
 * Represents a single item on the cafeteria menu.
 *
 * <p>Immutable identity fields (id, name, category) are {@code final}.
 * Price and availability may change day-to-day.
 */
public class MenuItem {

  private final String id;
  private final String name;
  private final String category;   // e.g. "Main Course", "Snack", "Beverage"
  private double price;            // in GHS (Ghana Cedis) — adjust to local currency
  private boolean available;

  public MenuItem(String id, String name, String category, double price) {
    this.id        = id;
    this.name      = name;
    this.category  = category;
    this.price     = price;
    this.available = true;
  }

  public String  getId()          { return id;        }
  public String  getName()        { return name;       }
  public String  getCategory()    { return category;   }
  public double  getPrice()       { return price;      }
  public boolean isAvailable()    { return available;  }

  public void setPrice(double price)          { this.price     = price;     }
  public void setAvailable(boolean available) { this.available = available; }

  @Override
  public String toString() {
    return String.format("[%s] %-28s %-14s GHS %.2f %s",
        id, name, category, price, available ? "" : "[UNAVAILABLE]");
  }
}
