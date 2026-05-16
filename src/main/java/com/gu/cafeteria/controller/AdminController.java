package com.gu.cafeteria.controller;

import com.gu.cafeteria.models.InventoryItem;
import com.gu.cafeteria.models.SalesRecord;
import com.gu.cafeteria.patterns.singleton.InventoryManager;
import com.gu.cafeteria.services.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

  private final ReportService reportService;

  public AdminController(ReportService reportService) {
    this.reportService = reportService;
  }

  /** GET /api/admin/inventory */
  @GetMapping("/inventory")
  public ResponseEntity<Collection<InventoryItem>> getInventory() {
    return ResponseEntity.ok(InventoryManager.getInstance().getAll());
  }

  /** GET /api/admin/inventory/low-stock */
  @GetMapping("/inventory/low-stock")
  public ResponseEntity<List<InventoryItem>> getLowStock() {
    return ResponseEntity.ok(InventoryManager.getInstance().getLowStockItems());
  }

  /** GET /api/admin/sales */
  @GetMapping("/sales")
  public ResponseEntity<Map<String, Object>> getSalesReport() {
    Map<String, Object> report = new HashMap<>();
    report.put("records",        reportService.getLedger());
    report.put("totalRevenue",   reportService.getTotalRevenue());
    report.put("transactions",   reportService.getTransactionCount());
    report.put("revenueByMethod",reportService.getRevenueByMethod());
    return ResponseEntity.ok(report);
  }
}
