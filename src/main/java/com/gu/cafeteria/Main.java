package com.gu.cafeteria;

import com.gu.cafeteria.patterns.observer.CustomerNotification;
import com.gu.cafeteria.patterns.observer.KitchenDisplay;
import com.gu.cafeteria.patterns.observer.LowStockAlert;
import com.gu.cafeteria.patterns.observer.OrderNotifier;
import com.gu.cafeteria.services.MenuService;
import com.gu.cafeteria.services.OrderService;
import com.gu.cafeteria.services.ReportService;
import com.gu.cafeteria.ui.ConsoleUI;

/**
 * Entry point — Greenfield University Smart Cafeteria Pre-Order & Inventory System.
 *
 * <p>Bootstraps all services and design-pattern components, then hands control
 * to the interactive {@link ConsoleUI}.
 *
 * <p>Design patterns wired here:
 * <ul>
 *   <li>Singleton  — InventoryManager (accessed inside services)</li>
 *   <li>Observer   — OrderNotifier with KitchenDisplay, CustomerNotification, LowStockAlert</li>
 *   <li>Factory    — OrderFactory (used inside ConsoleUI when placing orders)</li>
 *   <li>Strategy   — PaymentStrategy (chosen by the user at payment time)</li>
 * </ul>
 */
public class Main {

  public static void main(String[] args) {

    // Wire up Observer chain
    OrderNotifier notifier = new OrderNotifier();
    notifier.addObserver(new KitchenDisplay());
    notifier.addObserver(new CustomerNotification());
    notifier.addObserver(new LowStockAlert());

    // Bootstrap services
    MenuService   menuService   = new MenuService();
    OrderService  orderService  = new OrderService(notifier);
    ReportService reportService = new ReportService();

    // Launch interactive UI
    new ConsoleUI(menuService, orderService, reportService).start();
  }
}
