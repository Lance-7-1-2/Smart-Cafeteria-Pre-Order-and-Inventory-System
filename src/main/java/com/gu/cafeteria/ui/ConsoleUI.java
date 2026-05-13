package com.gu.cafeteria.ui;

import com.gu.cafeteria.models.MenuItem;
import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.OrderItem;
import com.gu.cafeteria.patterns.factory.OrderFactory;
import com.gu.cafeteria.patterns.observer.CustomerNotification;
import com.gu.cafeteria.patterns.observer.KitchenDisplay;
import com.gu.cafeteria.patterns.observer.LowStockAlert;
import com.gu.cafeteria.patterns.observer.OrderNotifier;
import com.gu.cafeteria.patterns.singleton.InventoryManager;
import com.gu.cafeteria.patterns.strategy.CardPayment;
import com.gu.cafeteria.patterns.strategy.CashPayment;
import com.gu.cafeteria.patterns.strategy.MobileMoneyPayment;
import com.gu.cafeteria.services.MenuService;
import com.gu.cafeteria.services.OrderService;
import com.gu.cafeteria.services.ReportService;

import java.util.Scanner;

/**
 * Console-based user interface for the GU Smart Cafeteria System.
 *
 * <p>Provides a menu-driven interaction loop for students, staff, and admins.
 * In a production system this would be replaced by a web or mobile front-end.
 */
public class ConsoleUI {

  private final MenuService   menuService;
  private final OrderService  orderService;
  private final ReportService reportService;
  private final Scanner       scanner;

  public ConsoleUI(MenuService menuService, OrderService orderService,
      ReportService reportService) {
    this.menuService   = menuService;
    this.orderService  = orderService;
    this.reportService = reportService;
    this.scanner       = new Scanner(System.in);
  }

  public void start() {
    printBanner();
    boolean running = true;
    while (running) {
      printMainMenu();
      String choice = scanner.nextLine().trim();
      switch (choice) {
        case "1": viewMenu();          break;
        case "2": placeOrder();        break;
        case "3": trackOrder();        break;
        case "4": viewInventory();     break;
        case "5": viewSalesReport();   break;
        case "0": running = false;     break;
        default:  System.out.println("  Invalid option. Please try again.");
      }
    }
    System.out.println("\n  Thank you for using GU Smart Cafeteria System. Goodbye!\n");
  }

  // ── Menu screens ────────────────────────────────────────────────────────────

  private void printBanner() {
    System.out.println("╔══════════════════════════════════════════════════════════╗");
    System.out.println("║     GREENFIELD UNIVERSITY — SMART CAFETERIA SYSTEM       ║");
    System.out.println("║          Pre-Order & Inventory Management v1.0           ║");
    System.out.println("╚══════════════════════════════════════════════════════════╝");
  }

  private void printMainMenu() {
    System.out.println("\n  ┌─────────────────────────────────┐");
    System.out.println("  │           MAIN MENU             │");
    System.out.println("  ├─────────────────────────────────┤");
    System.out.println("  │  1. View Menu                   │");
    System.out.println("  │  2. Place Pre-Order             │");
    System.out.println("  │  3. Track My Order              │");
    System.out.println("  │  4. View Inventory (Admin)      │");
    System.out.println("  │  5. Sales Report (Admin)        │");
    System.out.println("  │  0. Exit                        │");
    System.out.println("  └─────────────────────────────────┘");
    System.out.print("  Enter choice: ");
  }

  private void viewMenu() {
    menuService.printMenu();
  }

  private void placeOrder() {
    System.out.print("\n  Enter your Student/Staff ID: ");
    String customerId = scanner.nextLine().trim();

    System.out.println("  Order type: 1=Dine-In  2=Takeaway  3=Online");
    System.out.print("  Choice: ");
    String typeChoice = scanner.nextLine().trim();

    Order order;
    switch (typeChoice) {
      case "2": order = OrderFactory.createTakeawayOrder(customerId); break;
      case "3": order = OrderFactory.createOnlineOrder(customerId);   break;
      default:  order = OrderFactory.createDineInOrder(customerId);
    }

    menuService.printMenu();
    boolean addingItems = true;
    while (addingItems) {
      System.out.print("  Enter item ID to add (or 'done'): ");
      String itemId = scanner.nextLine().trim();
      if (itemId.equalsIgnoreCase("done")) { addingItems = false; continue; }
      MenuItem item = menuService.getById(itemId.toUpperCase());
      if (item == null || !item.isAvailable()) {
        System.out.println("  Item not found or unavailable. Try again.");
        continue;
      }
      System.out.print("  Quantity: ");
      try {
        int qty = Integer.parseInt(scanner.nextLine().trim());
        order.addItem(new OrderItem(item, qty));
        System.out.printf("  Added: %dx %s%n", qty, item.getName());
      } catch (NumberFormatException | IllegalArgumentException e) {
        System.out.println("  Invalid quantity.");
      }
    }

    if (order.getItems().isEmpty()) {
      System.out.println("  No items added. Order cancelled.");
      return;
    }

    System.out.printf("%n  Order total: GHS %.2f%n", order.getTotal());
    orderService.placeOrder(order);

    // Simulate kitchen workflow
    orderService.confirmOrder(order.getOrderId());
    orderService.startPreparing(order.getOrderId());
    orderService.markReady(order.getOrderId());

    // Payment
    System.out.println("\n  Payment method: 1=Cash  2=Mobile Money  3=Card");
    System.out.print("  Choice: ");
    String payChoice = scanner.nextLine().trim();
    boolean paid = false;
    switch (payChoice) {
      case "2":
        System.out.print("  Enter phone number: ");
        String phone = scanner.nextLine().trim();
        paid = orderService.processPayment(order.getOrderId(),
            new MobileMoneyPayment(phone), order.getTotal());
        break;
      case "3":
        paid = orderService.processPayment(order.getOrderId(),
            new CardPayment("**** **** **** 0000"), order.getTotal());
        break;
      default:
        System.out.print("  Enter cash amount: GHS ");
        try {
          double cash = Double.parseDouble(scanner.nextLine().trim());
          paid = orderService.processPayment(order.getOrderId(),
              new CashPayment(), cash);
        } catch (NumberFormatException e) {
          System.out.println("  Invalid amount.");
        }
    }

    if (paid) {
      orderService.completeOrder(order.getOrderId());
      reportService.record(order);
      System.out.println(order);
    }
  }

  private void trackOrder() {
    System.out.print("\n  Enter Order ID: ");
    String orderId = scanner.nextLine().trim();
    try {
      Order order = orderService.findOrThrow(orderId);
      System.out.printf("  Order %s — Status: %s | Paid: %s%n",
          order.getOrderId(), order.getStatus(), order.isPaid() ? "YES" : "NO");
    } catch (IllegalArgumentException e) {
      System.out.println("  " + e.getMessage());
    }
  }

  private void viewInventory() {
    InventoryManager.getInstance().printReport();
    System.out.println("  Low-stock items:");
    var low = InventoryManager.getInstance().getLowStockItems();
    if (low.isEmpty()) {
      System.out.println("  All stock levels are satisfactory.");
    } else {
      low.forEach(i -> System.out.println("  *** " + i));
    }
  }

  private void viewSalesReport() {
    reportService.printSalesReport();
  }
}
