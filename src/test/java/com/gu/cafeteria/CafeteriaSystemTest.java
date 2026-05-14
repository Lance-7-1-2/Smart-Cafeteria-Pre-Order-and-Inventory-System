package com.gu.cafeteria;

import com.gu.cafeteria.models.InventoryItem;
import com.gu.cafeteria.models.MenuItem;
import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.OrderItem;
import com.gu.cafeteria.patterns.factory.OrderFactory;
import com.gu.cafeteria.patterns.observer.CustomerNotification;
import com.gu.cafeteria.patterns.observer.KitchenDisplay;
import com.gu.cafeteria.patterns.observer.OrderNotifier;
import com.gu.cafeteria.patterns.singleton.InventoryManager;
import com.gu.cafeteria.patterns.strategy.CardPayment;
import com.gu.cafeteria.patterns.strategy.CashPayment;
import com.gu.cafeteria.patterns.strategy.MobileMoneyPayment;
import com.gu.cafeteria.persistence.DataStore;
import com.gu.cafeteria.services.MenuService;
import com.gu.cafeteria.services.OrderService;
import com.gu.cafeteria.services.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Phase 4 — Test Suite for the GU Smart Cafeteria System.
 *
 * <p>Covers: models, design patterns, services, and edge cases.
 * Run with: {@code mvn test}
 */
@DisplayName("GU Smart Cafeteria — Full Test Suite")
class CafeteriaSystemTest {

  // ── Shared fixtures ────────────────────────────────────────────────────────

  private MenuService   menuService;
  private OrderService  orderService;
  private ReportService reportService;
  private OrderNotifier notifier;

  @BeforeEach
  void setUp() {
    menuService   = new MenuService();
    // Use a temp DataStore per test so saved data on disk never bleeds between tests
    DataStore dataStore = new DataStore(System.getProperty("java.io.tmpdir") + "/gu_test_" + System.nanoTime());
    reportService = new ReportService(dataStore);
    notifier      = new OrderNotifier();
    notifier.addObserver(new KitchenDisplay());
    notifier.addObserver(new CustomerNotification());
    orderService  = new OrderService(notifier, dataStore, menuService);
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-01  Model Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-01 | Model Tests")
  class ModelTests {

    @Test
    @DisplayName("TC-01-01 | MenuItem initialises with correct values")
    void menuItemInit() {
      MenuItem item = new MenuItem("X1", "Test Dish", "Main Course", 15.00);
      assertEquals("X1",          item.getId());
      assertEquals("Test Dish",   item.getName());
      assertEquals("Main Course", item.getCategory());
      assertEquals(15.00,         item.getPrice(), 0.001);
      assertTrue(item.isAvailable());
    }

    @Test
    @DisplayName("TC-01-02 | OrderItem subtotal is price × quantity")
    void orderItemSubtotal() {
      MenuItem item = new MenuItem("X2", "Jollof", "Main Course", 20.00);
      OrderItem oi  = new OrderItem(item, 3);
      assertEquals(60.00, oi.getSubtotal(), 0.001);
    }

    @Test
    @DisplayName("TC-01-03 | OrderItem rejects zero or negative quantity")
    void orderItemInvalidQty() {
      MenuItem item = new MenuItem("X3", "Dish", "Main Course", 10.00);
      assertThrows(IllegalArgumentException.class, () -> new OrderItem(item, 0));
      assertThrows(IllegalArgumentException.class, () -> new OrderItem(item, -1));
    }

    @Test
    @DisplayName("TC-01-04 | Order total sums all line items")
    void orderTotal() {
      Order order = OrderFactory.createDineInOrder("STU-TEST");
      MenuItem a = new MenuItem("A1", "Dish A", "Main", 10.00);
      MenuItem b = new MenuItem("B1", "Dish B", "Main", 15.00);
      order.addItem(new OrderItem(a, 2)); // 20
      order.addItem(new OrderItem(b, 1)); // 15
      assertEquals(35.00, order.getTotal(), 0.001);
    }

    @Test
    @DisplayName("TC-01-05 | Order starts in PENDING status")
    void orderInitialStatus() {
      Order order = OrderFactory.createTakeawayOrder("STU-TEST");
      assertEquals(Order.Status.PENDING, order.getStatus());
      assertFalse(order.isPaid());
    }

    @Test
    @DisplayName("TC-01-06 | InventoryItem low-stock flag triggers correctly")
    void inventoryLowStock() {
      InventoryItem item = new InventoryItem("T1", "Rice", "kg", 5.0, 10.0);
      assertTrue(item.isLowStock());
      item.restock(10.0);
      assertFalse(item.isLowStock());
    }

    @Test
    @DisplayName("TC-01-07 | InventoryItem consume throws on insufficient stock")
    void inventoryConsumeInsufficient() {
      InventoryItem item = new InventoryItem("T2", "Beans", "kg", 3.0, 1.0);
      assertThrows(IllegalStateException.class, () -> item.consume(5.0));
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-02  Singleton Pattern Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-02 | Singleton Pattern — InventoryManager")
  class SingletonTests {

    @Test
    @DisplayName("TC-02-01 | getInstance always returns the same object")
    void singletonIdentity() {
      InventoryManager a = InventoryManager.getInstance();
      InventoryManager b = InventoryManager.getInstance();
      assertSame(a, b, "Both references must point to the same instance");
    }

    @Test
    @DisplayName("TC-02-02 | Singleton contains seeded inventory items")
    void singletonSeeded() {
      assertFalse(InventoryManager.getInstance().getAll().isEmpty());
    }

    @Test
    @DisplayName("TC-02-03 | Low-stock list is initially empty (all stock above reorder)")
    void singletonNoLowStock() {
      // Fresh singleton has all items well above reorder levels
      assertTrue(InventoryManager.getInstance().getLowStockItems().isEmpty());
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-03  Factory Pattern Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-03 | Factory Pattern — OrderFactory")
  class FactoryTests {

    @Test
    @DisplayName("TC-03-01 | createDineInOrder produces DINE_IN type")
    void factoryDineIn() {
      Order o = OrderFactory.createDineInOrder("STU-001");
      assertEquals(Order.Type.DINE_IN, o.getType());
      assertTrue(o.getOrderId().startsWith("DI-"));
    }

    @Test
    @DisplayName("TC-03-02 | createTakeawayOrder produces TAKEAWAY type")
    void factoryTakeaway() {
      Order o = OrderFactory.createTakeawayOrder("STU-002");
      assertEquals(Order.Type.TAKEAWAY, o.getType());
      assertTrue(o.getOrderId().startsWith("TA-"));
    }

    @Test
    @DisplayName("TC-03-03 | createOnlineOrder produces ONLINE type")
    void factoryOnline() {
      Order o = OrderFactory.createOnlineOrder("STU-003");
      assertEquals(Order.Type.ONLINE, o.getType());
      assertTrue(o.getOrderId().startsWith("ON-"));
    }

    @Test
    @DisplayName("TC-03-04 | Consecutive orders have unique IDs")
    void factoryUniqueIds() {
      Order o1 = OrderFactory.createDineInOrder("STU-001");
      Order o2 = OrderFactory.createDineInOrder("STU-001");
      assertNotEquals(o1.getOrderId(), o2.getOrderId());
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-04  Strategy Pattern Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-04 | Strategy Pattern — Payment")
  class StrategyTests {

    private Order buildPaidOrder() {
      Order o = OrderFactory.createDineInOrder("STU-PAY");
      o.addItem(new OrderItem(new MenuItem("P1", "Dish", "Main", 20.00), 1));
      return o;
    }

    @Test
    @DisplayName("TC-04-01 | CashPayment succeeds with exact amount")
    void cashExact() {
      Order o = buildPaidOrder();
      assertTrue(new CashPayment().processPayment(o, 20.00));
      assertTrue(o.isPaid());
      assertEquals("Cash", o.getPaymentMethod());
    }

    @Test
    @DisplayName("TC-04-02 | CashPayment succeeds with overpayment")
    void cashOverpay() {
      Order o = buildPaidOrder();
      assertTrue(new CashPayment().processPayment(o, 50.00));
    }

    @Test
    @DisplayName("TC-04-03 | CashPayment fails with insufficient amount")
    void cashInsufficient() {
      Order o = buildPaidOrder();
      assertFalse(new CashPayment().processPayment(o, 10.00));
      assertFalse(o.isPaid());
    }

    @Test
    @DisplayName("TC-04-04 | MobileMoneyPayment always succeeds (simulated)")
    void mobileMoney() {
      Order o = buildPaidOrder();
      assertTrue(new MobileMoneyPayment("0244000000").processPayment(o, o.getTotal()));
      assertTrue(o.isPaid());
      assertTrue(o.getPaymentMethod().contains("Mobile Money"));
    }

    @Test
    @DisplayName("TC-04-05 | CardPayment always succeeds (simulated)")
    void cardPayment() {
      Order o = buildPaidOrder();
      assertTrue(new CardPayment("**** **** **** 1234").processPayment(o, o.getTotal()));
      assertTrue(o.isPaid());
      assertTrue(o.getPaymentMethod().contains("Card"));
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-05  Observer Pattern Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-05 | Observer Pattern — OrderNotifier")
  class ObserverTests {

    @Test
    @DisplayName("TC-05-01 | Observer is notified on order placement")
    void observerNotifiedOnPlace() {
      boolean[] called = {false};
      notifier.addObserver(order -> called[0] = true);
      Order o = OrderFactory.createDineInOrder("STU-OBS");
      o.addItem(new OrderItem(new MenuItem("O1", "Dish", "Main", 10.00), 1));
      orderService.placeOrder(o);
      assertTrue(called[0]);
    }

    @Test
    @DisplayName("TC-05-02 | Observer receives correct order status on confirm")
    void observerStatusOnConfirm() {
      Order.Status[] received = {null};
      notifier.addObserver(order -> received[0] = order.getStatus());
      Order o = OrderFactory.createDineInOrder("STU-OBS2");
      o.addItem(new OrderItem(new MenuItem("O2", "Dish", "Main", 10.00), 1));
      orderService.placeOrder(o);
      orderService.confirmOrder(o.getOrderId());
      assertEquals(Order.Status.CONFIRMED, received[0]);
    }

    @Test
    @DisplayName("TC-05-03 | Removing observer stops notifications")
    void observerRemoval() {
      int[] count = {0};
      com.gu.cafeteria.patterns.observer.OrderObserver obs = order -> count[0]++;
      notifier.addObserver(obs);
      notifier.removeObserver(obs);
      Order o = OrderFactory.createDineInOrder("STU-OBS3");
      o.addItem(new OrderItem(new MenuItem("O3", "Dish", "Main", 10.00), 1));
      orderService.placeOrder(o);
      assertEquals(0, count[0]);
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-06  OrderService Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-06 | OrderService — Lifecycle & Business Rules")
  class OrderServiceTests {

    private Order makeOrder(String customerId) {
      Order o = OrderFactory.createDineInOrder(customerId);
      o.addItem(new OrderItem(new MenuItem("S1", "Dish", "Main", 15.00), 1));
      return o;
    }

    @Test
    @DisplayName("TC-06-01 | Full lifecycle: PENDING → COMPLETED")
    void fullLifecycle() {
      Order o = makeOrder("STU-LC");
      orderService.placeOrder(o);
      orderService.confirmOrder(o.getOrderId());
      orderService.startPreparing(o.getOrderId());
      orderService.markReady(o.getOrderId());
      orderService.completeOrder(o.getOrderId());
      assertEquals(Order.Status.COMPLETED, o.getStatus());
    }

    @Test
    @DisplayName("TC-06-02 | Empty order throws IllegalArgumentException")
    void emptyOrderRejected() {
      Order o = OrderFactory.createDineInOrder("STU-EMPTY");
      assertThrows(IllegalArgumentException.class, () -> orderService.placeOrder(o));
    }

    @Test
    @DisplayName("TC-06-03 | Cancel PENDING order succeeds")
    void cancelPending() {
      Order o = makeOrder("STU-CANCEL");
      orderService.placeOrder(o);
      orderService.cancelOrder(o.getOrderId());
      assertEquals(Order.Status.CANCELLED, o.getStatus());
    }

    @Test
    @DisplayName("TC-06-04 | Cancel PREPARING order throws IllegalStateException")
    void cancelPreparingFails() {
      Order o = makeOrder("STU-CANCEL2");
      orderService.placeOrder(o);
      orderService.confirmOrder(o.getOrderId());
      orderService.startPreparing(o.getOrderId());
      assertThrows(IllegalStateException.class,
          () -> orderService.cancelOrder(o.getOrderId()));
    }

    @Test
    @DisplayName("TC-06-05 | findOrThrow throws for unknown order ID")
    void findOrThrowUnknown() {
      assertThrows(IllegalArgumentException.class,
          () -> orderService.findOrThrow("NONEXISTENT-999"));
    }

    @Test
    @DisplayName("TC-06-06 | getByCustomer returns only that customer's orders")
    void getByCustomer() {
      Order o1 = makeOrder("STU-A");
      Order o2 = makeOrder("STU-B");
      orderService.placeOrder(o1);
      orderService.placeOrder(o2);
      assertEquals(1, orderService.getByCustomer("STU-A").size());
      assertEquals(1, orderService.getByCustomer("STU-B").size());
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-07  MenuService Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-07 | MenuService")
  class MenuServiceTests {

    @Test
    @DisplayName("TC-07-01 | Menu is seeded with items")
    void menuSeeded() {
      assertFalse(menuService.getAvailable().isEmpty());
    }

    @Test
    @DisplayName("TC-07-02 | getById returns correct item")
    void getById() {
      MenuItem item = menuService.getById("M001");
      assertNotNull(item);
      assertEquals("Rice + Beans", item.getName());
    }

    @Test
    @DisplayName("TC-07-03 | getById returns null for unknown ID")
    void getByIdUnknown() {
      assertNull(menuService.getById("ZZZZ"));
    }

    @Test
    @DisplayName("TC-07-04 | getByCategory filters correctly")
    void getByCategory() {
      var beverages = menuService.getByCategory("Beverage");
      assertFalse(beverages.isEmpty());
      beverages.forEach(i -> assertEquals("Beverage", i.getCategory()));
    }

    @Test
    @DisplayName("TC-07-05 | Unavailable items excluded from getAvailable")
    void unavailableExcluded() {
      MenuItem item = menuService.getById("M001");
      item.setAvailable(false);
      assertFalse(menuService.getAvailable().contains(item));
      item.setAvailable(true); // restore
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // TC-08  ReportService Tests
  // ══════════════════════════════════════════════════════════════════════════

  @Nested
  @DisplayName("TC-08 | ReportService")
  class ReportServiceTests {

    @Test
    @DisplayName("TC-08-01 | Revenue accumulates correctly")
    void revenueAccumulates() {
      Order o1 = OrderFactory.createDineInOrder("STU-R1");
      o1.addItem(new OrderItem(new MenuItem("R1", "Dish", "Main", 20.00), 1));
      o1.setPaid(true); o1.setPaymentMethod("Cash");

      Order o2 = OrderFactory.createDineInOrder("STU-R2");
      o2.addItem(new OrderItem(new MenuItem("R2", "Dish", "Main", 30.00), 1));
      o2.setPaid(true); o2.setPaymentMethod("Mobile Money");

      reportService.record(o1);
      reportService.record(o2);

      assertEquals(50.00, reportService.getTotalRevenue(), 0.001);
      assertEquals(2,     reportService.getTransactionCount());
    }

    @Test
    @DisplayName("TC-08-02 | Unpaid orders are not recorded")
    void unpaidNotRecorded() {
      Order o = OrderFactory.createDineInOrder("STU-R3");
      o.addItem(new OrderItem(new MenuItem("R3", "Dish", "Main", 10.00), 1));
      // isPaid = false by default
      reportService.record(o);
      assertEquals(0, reportService.getTransactionCount());
    }
  }
}
