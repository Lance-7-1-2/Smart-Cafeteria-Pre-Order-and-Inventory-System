package com.gu.cafeteria.ui;

import com.gu.cafeteria.models.MenuItem;
import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.OrderItem;
import com.gu.cafeteria.patterns.factory.OrderFactory;
import com.gu.cafeteria.patterns.singleton.InventoryManager;
import com.gu.cafeteria.patterns.strategy.CardPayment;
import com.gu.cafeteria.patterns.strategy.CashPayment;
import com.gu.cafeteria.patterns.strategy.MobileMoneyPayment;
import com.gu.cafeteria.services.MenuService;
import com.gu.cafeteria.services.OrderService;
import com.gu.cafeteria.services.ReportService;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface for the GU Smart Cafeteria System.
 *
 * <p>Two separate panels:
 * <ul>
 *   <li>Customer Panel — browse menu, place order, pay, track order status.</li>
 *   <li>Kitchen Panel  — view pending orders, confirm, prepare, mark ready, complete.</li>
 * </ul>
 * This separation means orders sit in real intermediate states so Track Order
 * shows meaningful live status updates.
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

  // ── Entry point ─────────────────────────────────────────────────────────────

  public void start() {
    printBanner();
    boolean running = true;
    while (running) {
      printMainMenu();
      switch (scanner.nextLine().trim()) {
        case "1": customerPanel(); break;
        case "2": kitchenPanel();  break;
        case "3": adminPanel();    break;
        case "0": running = false; break;
        default:  System.out.println("  Invalid option. Try again.");
      }
    }
    System.out.println("\n  Thank you for using GU Smart Cafeteria System. Goodbye!\n");
  }

  // ── Main menu ────────────────────────────────────────────────────────────────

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
    System.out.println("  │  1. Customer Panel              │");
    System.out.println("  │  2. Kitchen Panel               │");
    System.out.println("  │  3. Admin Panel                 │");
    System.out.println("  │  0. Exit                        │");
    System.out.println("  └─────────────────────────────────┘");
    System.out.print("  Enter choice: ");
  }

  // ══════════════════════════════════════════════════════════════════════════
  // CUSTOMER PANEL
  // ══════════════════════════════════════════════════════════════════════════

  private void customerPanel() {
    boolean running = true;
    while (running) {
      System.out.println("\n  ┌─────────────────────────────────┐");
      System.out.println("  │         CUSTOMER PANEL          │");
      System.out.println("  ├─────────────────────────────────┤");
      System.out.println("  │  1. View Menu                   │");
      System.out.println("  │  2. Place Pre-Order             │");
      System.out.println("  │  3. Pay for Order               │");
      System.out.println("  │  4. Track My Order              │");
      System.out.println("  │  0. Back                        │");
      System.out.println("  └─────────────────────────────────┘");
      System.out.print("  Enter choice: ");
      switch (scanner.nextLine().trim()) {
        case "1": viewMenu();      break;
        case "2": placeOrder();    break;
        case "3": payForOrder();   break;
        case "4": trackOrder();    break;
        case "0": running = false; break;
        default:  System.out.println("  Invalid option.");
      }
    }
  }

  private void viewMenu() {
    menuService.printMenu();
  }

  private void placeOrder() {
    System.out.print("\n  Enter your Student/Staff ID: ");
    String customerId = scanner.nextLine().trim();
    if (customerId.isEmpty()) { System.out.println("  ID cannot be empty."); return; }

    System.out.println("  Order type:  1=Dine-In  2=Takeaway  3=Online");
    System.out.print("  Choice: ");
    Order order;
    switch (scanner.nextLine().trim()) {
      case "2": order = OrderFactory.createTakeawayOrder(customerId); break;
      case "3": order = OrderFactory.createOnlineOrder(customerId);   break;
      default:  order = OrderFactory.createDineInOrder(customerId);
    }

    menuService.printMenu();
    while (true) {
      System.out.print("  Enter item ID to add (or 'done'): ");
      String input = scanner.nextLine().trim();
      if (input.equalsIgnoreCase("done")) break;
      MenuItem item = menuService.getById(input.toUpperCase());
      if (item == null || !item.isAvailable()) {
        System.out.println("  Item not found or unavailable. Try again.");
        continue;
      }
      System.out.print("  Quantity: ");
      try {
        int qty = Integer.parseInt(scanner.nextLine().trim());
        order.addItem(new OrderItem(item, qty));
        System.out.printf("  Added: %dx %s%n", qty, item.getName());
      } catch (IllegalArgumentException e) {
        System.out.println("  Invalid quantity.");
      }
    }

    if (order.getItems().isEmpty()) {
      System.out.println("  No items added. Order cancelled.");
      return;
    }

    System.out.printf("%n  Order total: GHS %.2f%n", order.getTotal());
    orderService.placeOrder(order);

    System.out.println("\n  ✔ Order placed! Your Order ID is: " + order.getOrderId());
    System.out.println("  Keep this ID to track your order and pay when it is READY.");
  }

  private void payForOrder() {
    System.out.print("\n  Enter your Order ID: ");
    String orderId = scanner.nextLine().trim();
    Order order;
    try {
      order = orderService.findOrThrow(orderId);
    } catch (IllegalArgumentException e) {
      System.out.println("  " + e.getMessage());
      return;
    }

    if (order.isPaid()) {
      System.out.println("  This order is already paid.");
      return;
    }
    if (order.getStatus() != Order.Status.READY) {
      System.out.printf("  Order is currently %s — payment is only accepted when status is READY.%n",
          order.getStatus());
      return;
    }

    System.out.printf("  Order total: GHS %.2f%n", order.getTotal());
    System.out.println("  Payment method:  1=Cash  2=Mobile Money  3=Card");
    System.out.print("  Choice: ");
    boolean paid = false;
    switch (scanner.nextLine().trim()) {
      case "2":
        System.out.print("  Enter phone number: ");
        paid = orderService.processPayment(orderId,
            new MobileMoneyPayment(scanner.nextLine().trim()), order.getTotal());
        break;
      case "3":
        paid = orderService.processPayment(orderId,
            new CardPayment("**** **** **** 0000"), order.getTotal());
        break;
      default:
        System.out.print("  Enter cash amount: GHS ");
        try {
          double cash = Double.parseDouble(scanner.nextLine().trim());
          paid = orderService.processPayment(orderId, new CashPayment(), cash);
        } catch (NumberFormatException e) {
          System.out.println("  Invalid amount.");
        }
    }

    if (paid) {
      orderService.completeOrder(orderId);
      reportService.record(order);
      System.out.println(order);
    }
  }

  private void trackOrder() {
    System.out.print("\n  Enter your Order ID: ");
    String orderId = scanner.nextLine().trim();
    try {
      Order order = orderService.findOrThrow(orderId);
      System.out.println("\n  ┌──────────────────────────────────────────────┐");
      System.out.printf( "  │  Order ID : %-32s│%n", order.getOrderId());
      System.out.printf( "  │  Customer : %-32s│%n", order.getCustomerId());
      System.out.printf( "  │  Type     : %-32s│%n", order.getType());
      System.out.printf( "  │  Status   : %-32s│%n", order.getStatus());
      System.out.printf( "  │  Paid     : %-32s│%n", order.isPaid() ? "YES" : "NO");
      System.out.printf( "  │  Total    : GHS %-29.2f│%n", order.getTotal());
      System.out.println("  └──────────────────────────────────────────────┘");
      printStatusGuide(order.getStatus());
    } catch (IllegalArgumentException e) {
      System.out.println("  " + e.getMessage());
    }
  }

  private void printStatusGuide(Order.Status status) {
    switch (status) {
      case PENDING:
        System.out.println("  ⏳ Your order has been received and is waiting for kitchen confirmation.");
        break;
      case CONFIRMED:
        System.out.println("  ✔  Your order is confirmed — kitchen will start preparing it shortly.");
        break;
      case PREPARING:
        System.out.println("  🍳 Your order is being prepared by the kitchen team.");
        break;
      case READY:
        System.out.println("  🔔 Your order is READY! Please proceed to pay and collect.");
        break;
      case COMPLETED:
        System.out.println("  ✅ Order complete. Enjoy your meal!");
        break;
      case CANCELLED:
        System.out.println("  ❌ This order was cancelled. Contact the cafeteria for assistance.");
        break;
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // KITCHEN PANEL
  // ══════════════════════════════════════════════════════════════════════════

  private void kitchenPanel() {
    boolean running = true;
    while (running) {
      System.out.println("\n  ┌─────────────────────────────────┐");
      System.out.println("  │         KITCHEN PANEL           │");
      System.out.println("  ├─────────────────────────────────┤");
      System.out.println("  │  1. View Pending Orders         │");
      System.out.println("  │  2. Confirm Order               │");
      System.out.println("  │  3. Start Preparing Order       │");
      System.out.println("  │  4. Mark Order as Ready         │");
      System.out.println("  │  5. Cancel Order                │");
      System.out.println("  │  0. Back                        │");
      System.out.println("  └─────────────────────────────────┘");
      System.out.print("  Enter choice: ");
      switch (scanner.nextLine().trim()) {
        case "1": viewActiveOrders();  break;
        case "2": confirmOrder();      break;
        case "3": startPreparing();    break;
        case "4": markReady();         break;
        case "5": cancelOrder();       break;
        case "0": running = false;     break;
        default:  System.out.println("  Invalid option.");
      }
    }
  }

  private void viewActiveOrders() {
    List<Order> active = orderService.getActiveOrders();
    if (active.isEmpty()) {
      System.out.println("\n  No active orders at the moment.");
      return;
    }
    System.out.println("\n  ── Active Orders ──────────────────────────────────────────");
    System.out.printf("  %-24s %-15s %-12s %-10s %s%n",
        "Order ID", "Customer", "Type", "Status", "Total");
    System.out.println("  ──────────────────────────────────────────────────────────");
    for (Order o : active) {
      System.out.printf("  %-24s %-15s %-12s %-10s GHS %.2f%n",
          o.getOrderId(), o.getCustomerId(), o.getType(),
          o.getStatus(), o.getTotal());
    }
    System.out.println("  ──────────────────────────────────────────────────────────");
  }

  private void confirmOrder() {
    System.out.print("\n  Enter Order ID to confirm: ");
    applyKitchenAction(scanner.nextLine().trim(), "confirm");
  }

  private void startPreparing() {
    System.out.print("\n  Enter Order ID to start preparing: ");
    applyKitchenAction(scanner.nextLine().trim(), "prepare");
  }

  private void markReady() {
    System.out.print("\n  Enter Order ID to mark as ready: ");
    applyKitchenAction(scanner.nextLine().trim(), "ready");
  }

  private void cancelOrder() {
    System.out.print("\n  Enter Order ID to cancel: ");
    applyKitchenAction(scanner.nextLine().trim(), "cancel");
  }

  private void applyKitchenAction(String orderId, String action) {
    try {
      switch (action) {
        case "confirm": orderService.confirmOrder(orderId);    break;
        case "prepare": orderService.startPreparing(orderId); break;
        case "ready":   orderService.markReady(orderId);      break;
        case "cancel":  orderService.cancelOrder(orderId);    break;
      }
    } catch (IllegalArgumentException | IllegalStateException e) {
      System.out.println("  Error: " + e.getMessage());
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // ADMIN PANEL
  // ══════════════════════════════════════════════════════════════════════════

  private void adminPanel() {
    boolean running = true;
    while (running) {
      System.out.println("\n  ┌─────────────────────────────────┐");
      System.out.println("  │          ADMIN PANEL            │");
      System.out.println("  ├─────────────────────────────────┤");
      System.out.println("  │  1. View Inventory              │");
      System.out.println("  │  2. Sales Report                │");
      System.out.println("  │  0. Back                        │");
      System.out.println("  └─────────────────────────────────┘");
      System.out.print("  Enter choice: ");
      switch (scanner.nextLine().trim()) {
        case "1": viewInventory();   break;
        case "2": viewSalesReport(); break;
        case "0": running = false;   break;
        default:  System.out.println("  Invalid option.");
      }
    }
  }

  private void viewInventory() {
    InventoryManager.getInstance().printReport();
    List<?> low = InventoryManager.getInstance().getLowStockItems();
    if (low.isEmpty()) {
      System.out.println("  All stock levels are satisfactory.");
    } else {
      System.out.println("  Low-stock items:");
      low.forEach(i -> System.out.println("  *** " + i));
    }
  }

  private void viewSalesReport() {
    reportService.printSalesReport();
  }
}
