package com.gu.cafeteria.models;

/**
 * A single line item inside an {@link Order}: one menu item plus a quantity.
 */
public class OrderItem {

  private final MenuItem menuItem;
  private int quantity;

  public OrderItem(MenuItem menuItem, int quantity) {
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be > 0.");
    }
    this.menuItem = menuItem;
    this.quantity = quantity;
  }

  public MenuItem getMenuItem() { return menuItem; }
  public int      getQuantity() { return quantity; }
  public void     setQuantity(int quantity) { this.quantity = quantity; }

  /** Line-item subtotal. */
  public double getSubtotal() {
    return menuItem.getPrice() * quantity;
  }

  @Override
  public String toString() {
    return String.format("  %dx %-28s @ GHS %6.2f = GHS %7.2f",
        quantity, menuItem.getName(), menuItem.getPrice(), getSubtotal());
  }
}
