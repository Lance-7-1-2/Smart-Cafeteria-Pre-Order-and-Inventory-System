package com.gu.cafeteria.services;

import com.gu.cafeteria.models.Order;
import com.gu.cafeteria.models.SalesRecord;
import com.gu.cafeteria.persistence.DataStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

  private final List<SalesRecord> ledger;
  private final DataStore dataStore;

  public ReportService(DataStore dataStore) {
    this.dataStore = dataStore;
    this.ledger    = new ArrayList<>(dataStore.loadSalesRecords());
  }

  public void record(Order order) {
    if (!order.isPaid()) return;
    SalesRecord rec = new SalesRecord(
        order.getOrderId(), order.getCustomerId(),
        order.getTotal(), order.getPaymentMethod());
    ledger.add(rec);
    dataStore.saveSalesRecord(rec);
  }

  public List<SalesRecord> getLedger()        { return ledger; }
  public double getTotalRevenue()             { return ledger.stream().mapToDouble(SalesRecord::getAmount).sum(); }
  public int    getTransactionCount()         { return ledger.size(); }

  public Map<String, Double> getRevenueByMethod() {
    return ledger.stream().collect(
        Collectors.groupingBy(SalesRecord::getPaymentMethod,
            Collectors.summingDouble(SalesRecord::getAmount)));
  }

  public void printSalesReport() {}
}
