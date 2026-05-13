package com.gu.cafeteria;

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

/**
 * Entry point — Greenfield University Smart Cafeteria Pre-Order & Inventory System.
 *
 * <p>Runs a scripted demo that exercises all four design patterns:
 * <ol>
 *   <li><b>Singleton</b>  — InventoryManager: one shared inventory state.</li>
 *   <li><b>Observer</b>   — OrderNotifier: kitchen, customer, and stock alert notified automatically.</li>
 *   <li><b>Factory</b>    — OrderFactory: consistent, type-safe order creation.</li>
 *   <li><b>Strategy</b>   — PaymentStrategy: pluggable payment methods at runtime.</li>
 * </ol>
 *
 * <p>Case study: Greenfield University (GU), 5,000 students & staff, 1,200+ meals/day.
 */
public class Main {

  public static void main(String[] args) {

    banner("GU Smart Cafeteria Pre-Order & Inventory System  v1.0");

    // ── Step 1: Bootstrap services ───────────────────────────────────────────

    // SINGLETON — one shared inventory for the entire application
    InventoryManager inventory = InventoryManager.getInstance();
    inventory.printReport();

    MenuService   menuService   = new MenuService();
    ReportService reportService = new ReportService();
    menuService.printMenu();

    // OBSERVER — wire up three concrete observers
    OrderNotifier notifier = new OrderNotifier();
    notifier.addObserver(new KitchenDisplay());        // kitchen screen
    notifier.addObserver(new CustomerNotification());  // customer SMS/push
    notifier.addObserver(new LowStockAlert());         // stock alert on completion

    OrderService orderService = new OrderService(notifier);

    // ── Scenario 1: Student "Ama" — Dine-In, Mobile Money ───────────────────

    section("SCENARIO 1: Ama places a Dine-In pre-order");

    // FACTORY — consistent order creation with auto-generated IDs
    Order amaOrder = OrderFactory.createDineInOrder("STU-001-Ama");

    MenuItem jollof  = menuService.getById("M004"); // Jollof Rice + Chicken  GHS 20
    MenuItem juice   = menuService.getById("M011"); // Fresh Juice             GHS  7
    MenuItem pie     = menuService.getById("M006"); // Meat Pie                GHS  5

    amaOrder.addItem(new OrderItem(jollof, 1));
    amaOrder.addItem(new OrderItem(juice,  1));
    amaOrder.addItem(new OrderItem(pie,    2));

    orderService.placeOrder(amaOrder);
    orderService.confirmOrder(amaOrder.getOrderId());
    orderService.startPreparing(amaOrder.getOrderId());
    orderService.markReady(amaOrder.getOrderId());

    section("PAYMENT: Mobile Money");
    // STRATEGY — payment algorithm injected at runtime
    orderService.processPayment(amaOrder.getOrderId(),
        new MobileMoneyPayment("0244001001"), amaOrder.getTotal());
    orderService.completeOrder(amaOrder.getOrderId());
    reportService.record(amaOrder);
    System.out.println(amaOrder);

    // ── Scenario 2: Staff "Kofi" — Takeaway, Cash ───────────────────────────

    section("SCENARIO 2: Kofi places a Takeaway order");

    Order kofiOrder = OrderFactory.createTakeawayOrder("STF-002-Kofi");
    kofiOrder.addItem(new OrderItem(menuService.getById("M001"), 2)); // Rice+Beans x2
    kofiOrder.addItem(new OrderItem(menuService.getById("M009"), 2)); // Water x2
    kofiOrder.addItem(new OrderItem(menuService.getById("M013"), 1)); // Fruit Salad

    orderService.placeOrder(kofiOrder);
    orderService.confirmOrder(kofiOrder.getOrderId());
    orderService.startPreparing(kofiOrder.getOrderId());
    orderService.markReady(kofiOrder.getOrderId());

    section("PAYMENT: Cash");
    // STRATEGY — different algorithm, zero changes to OrderService
    orderService.processPayment(kofiOrder.getOrderId(),
        new CashPayment(), 50.00); // Kofi pays GHS 50
    orderService.completeOrder(kofiOrder.getOrderId());
    reportService.record(kofiOrder);
    System.out.println(kofiOrder);

    // ── Scenario 3: Student "Efua" — Online, Card ───────────────────────────

    section("SCENARIO 3: Efua places an Online pre-order");

    Order efuaOrder = OrderFactory.createOnlineOrder("STU-003-Efua");
    efuaOrder.addItem(new OrderItem(menuService.getById("M005"), 1)); // Banku+Tilapia
    efuaOrder.addItem(new OrderItem(menuService.getById("M010"), 2)); // Soft Drink x2

    orderService.placeOrder(efuaOrder);
    orderService.confirmOrder(efuaOrder.getOrderId());
    orderService.startPreparing(efuaOrder.getOrderId());
    orderService.markReady(efuaOrder.getOrderId());

    section("PAYMENT: Card");
    orderService.processPayment(efuaOrder.getOrderId(),
        new CardPayment("**** **** **** 4242"), efuaOrder.getTotal());
    orderService.completeOrder(efuaOrder.getOrderId());
    reportService.record(efuaOrder);
    System.out.println(efuaOrder);

    // ── Step 4: Inventory & Sales Reports ───────────────────────────────────

    section("INVENTORY STATUS");
    // SINGLETON — same instance, same data
    InventoryManager.getInstance().printReport();

    section("SALES REPORT");
    reportService.printSalesReport();

    banner("Demo Complete — All Patterns Exercised Successfully");
  }

  private static void banner(String text) {
    String line = "═".repeat(text.length() + 4);
    System.out.println("\n╔" + line + "╗");
    System.out.println("║  " + text + "  ║");
    System.out.println("╚" + line + "╝\n");
  }

  private static void section(String title) {
    System.out.println("\n─── " + title + " " + "─".repeat(Math.max(0, 55 - title.length())));
  }
}
