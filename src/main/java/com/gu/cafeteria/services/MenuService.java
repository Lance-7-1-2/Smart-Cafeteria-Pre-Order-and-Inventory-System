package com.gu.cafeteria.services;

import com.gu.cafeteria.models.MenuItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Manages the cafeteria menu — loading, querying, and displaying items.
 *
 * <p>In a full application this would query a relational database.
 * For the prototype, data is seeded in memory.
 */
public class MenuService {

  private final Map<String, MenuItem> menu = new HashMap<>();

  public MenuService() { seedMenu(); }

  private void seedMenu() {
    // Main Courses
    add(new MenuItem("M001", "Rice + Beans",          "Main Course", 12.00));
    add(new MenuItem("M002", "Rice + Chicken Stew",   "Main Course", 18.00));
    add(new MenuItem("M003", "Fufu + Light Soup",     "Main Course", 15.00));
    add(new MenuItem("M004", "Jollof Rice + Chicken", "Main Course", 20.00));
    add(new MenuItem("M005", "Banku + Tilapia",       "Main Course", 22.00));
    // Snacks
    add(new MenuItem("M006", "Meat Pie",              "Snack",        5.00));
    add(new MenuItem("M007", "Spring Rolls (3 pcs)",  "Snack",        6.00));
    add(new MenuItem("M008", "Boiled Eggs (2 pcs)",   "Snack",        4.00));
    // Beverages
    add(new MenuItem("M009", "Bottled Water (500ml)", "Beverage",     3.00));
    add(new MenuItem("M010", "Soft Drink (330ml)",    "Beverage",     5.00));
    add(new MenuItem("M011", "Fresh Juice (250ml)",   "Beverage",     7.00));
    add(new MenuItem("M012", "Tea / Coffee",          "Beverage",     4.00));
    // Desserts
    add(new MenuItem("M013", "Fruit Salad",           "Dessert",      8.00));
    add(new MenuItem("M014", "Ice Cream (1 scoop)",   "Dessert",      6.00));
  }

  public void add(MenuItem item)              { menu.put(item.getId(), item); }
  public MenuItem getById(String id)          { return menu.get(id);          }

  public List<MenuItem> getAvailable() {
    return menu.values().stream()
        .filter(MenuItem::isAvailable)
        .collect(Collectors.toList());
  }

  public List<MenuItem> getByCategory(String category) {
    return menu.values().stream()
        .filter(i -> i.getCategory().equalsIgnoreCase(category) && i.isAvailable())
        .collect(Collectors.toList());
  }

  public void printMenu() {
    System.out.println("\n╔══════════════════════════════════════════════════════════╗");
    System.out.println("║          GREENFIELD UNIVERSITY CAFETERIA MENU            ║");
    System.out.println("╠══════════════════════════════════════════════════════════╣");
    Map<String, List<MenuItem>> grouped = new HashMap<>();
    for (MenuItem item : menu.values()) {
      grouped.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
    }
    for (Map.Entry<String, List<MenuItem>> entry : grouped.entrySet()) {
      System.out.println("\n  ── " + entry.getKey() + " ──");
      entry.getValue().forEach(i -> System.out.println("  " + i));
    }
    System.out.println("\n╚══════════════════════════════════════════════════════════╝\n");
  }
}
