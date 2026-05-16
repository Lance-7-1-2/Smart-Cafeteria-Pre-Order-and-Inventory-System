package com.gu.cafeteria.controller;

import com.gu.cafeteria.models.MenuItem;
import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.OrderItem;
import com.gu.cafeteria.patterns.factory.OrderFactory;
import com.gu.cafeteria.patterns.strategy.CardPayment;
import com.gu.cafeteria.patterns.strategy.CashPayment;
import com.gu.cafeteria.patterns.strategy.MobileMoneyPayment;
import com.gu.cafeteria.patterns.strategy.PaymentStrategy;
import com.gu.cafeteria.services.MenuService;
import com.gu.cafeteria.services.OrderService;
import com.gu.cafeteria.services.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  private final OrderService  orderService;
  private final MenuService   menuService;
  private final ReportService reportService;

  public OrderController(OrderService orderService, MenuService menuService,
      ReportService reportService) {
    this.orderService  = orderService;
    this.menuService   = menuService;
    this.reportService = reportService;
  }

  /** GET /api/orders — all orders */
  @GetMapping
  public ResponseEntity<List<Order>> getAllOrders() {
    return ResponseEntity.ok(orderService.getAllOrders());
  }

  /** GET /api/orders/active — kitchen queue */
  @GetMapping("/active")
  public ResponseEntity<List<Order>> getActiveOrders() {
    return ResponseEntity.ok(orderService.getActiveOrders());
  }

  /** GET /api/orders/{id} — track a single order */
  @GetMapping("/{id}")
  public ResponseEntity<?> getOrder(@PathVariable String id) {
    try {
      return ResponseEntity.ok(orderService.findOrThrow(id));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * POST /api/orders — place a new order.
   * Body: { "customerId": "STU-001", "type": "DINE_IN",
   *         "items": [{"itemId":"M004","quantity":1}] }
   */
  @PostMapping
  public ResponseEntity<?> placeOrder(@RequestBody PlaceOrderRequest req) {
    try {
      Order order;
      switch (req.type.toUpperCase()) {
        case "TAKEAWAY": order = OrderFactory.createTakeawayOrder(req.customerId); break;
        case "ONLINE":   order = OrderFactory.createOnlineOrder(req.customerId);   break;
        default:         order = OrderFactory.createDineInOrder(req.customerId);
      }
      for (PlaceOrderRequest.ItemLine line : req.items) {
        MenuItem mi = menuService.getById(line.itemId);
        if (mi == null) return ResponseEntity.badRequest().body("Item not found: " + line.itemId);
        order.addItem(new OrderItem(mi, line.quantity));
      }
      orderService.placeOrder(order);
      return ResponseEntity.ok(order);
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  /** PUT /api/orders/{id}/confirm */
  @PutMapping("/{id}/confirm")
  public ResponseEntity<?> confirm(@PathVariable String id) {
    return kitchenAction(id, "confirm");
  }

  /** PUT /api/orders/{id}/prepare */
  @PutMapping("/{id}/prepare")
  public ResponseEntity<?> prepare(@PathVariable String id) {
    return kitchenAction(id, "prepare");
  }

  /** PUT /api/orders/{id}/ready */
  @PutMapping("/{id}/ready")
  public ResponseEntity<?> ready(@PathVariable String id) {
    return kitchenAction(id, "ready");
  }

  /** PUT /api/orders/{id}/cancel */
  @PutMapping("/{id}/cancel")
  public ResponseEntity<?> cancel(@PathVariable String id) {
    return kitchenAction(id, "cancel");
  }

  /**
   * POST /api/orders/{id}/pay
   * Body: { "method": "CASH"|"MOBILE_MONEY"|"CARD",
   *         "amount": 50.00, "phone": "0244001001" }
   */
  @PostMapping("/{id}/pay")
  public ResponseEntity<?> pay(@PathVariable String id, @RequestBody PayRequest req) {
    try {
      Order order = orderService.findOrThrow(id);
      if (order.getStatus() != Order.Status.READY) {
        return ResponseEntity.badRequest().body("Order must be READY before payment.");
      }
      PaymentStrategy strategy;
      switch (req.method.toUpperCase()) {
        case "MOBILE_MONEY": strategy = new MobileMoneyPayment(req.phone != null ? req.phone : ""); break;
        case "CARD":         strategy = new CardPayment("**** **** **** 0000"); break;
        default:             strategy = new CashPayment();
      }
      boolean ok = orderService.processPayment(id, strategy, req.amount);
      if (ok) {
        orderService.completeOrder(id);
        reportService.record(order);
        return ResponseEntity.ok(order);
      }
      return ResponseEntity.badRequest().body("Payment failed — insufficient amount.");
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  private ResponseEntity<?> kitchenAction(String id, String action) {
    try {
      switch (action) {
        case "confirm": orderService.confirmOrder(id);    break;
        case "prepare": orderService.startPreparing(id); break;
        case "ready":   orderService.markReady(id);      break;
        case "cancel":  orderService.cancelOrder(id);    break;
      }
      return ResponseEntity.ok(orderService.findOrThrow(id));
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  // ── Request DTOs ────────────────────────────────────────────────────────────

  public static class PlaceOrderRequest {
    public String customerId;
    public String type;
    public List<ItemLine> items;

    public static class ItemLine {
      public String itemId;
      public int    quantity;
    }
  }

  public static class PayRequest {
    public String method;
    public double amount;
    public String phone;
  }
}
