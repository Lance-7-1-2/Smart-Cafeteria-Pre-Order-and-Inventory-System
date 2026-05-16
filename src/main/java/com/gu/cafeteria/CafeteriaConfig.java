package com.gu.cafeteria;

import com.gu.cafeteria.patterns.observer.CustomerNotification;
import com.gu.cafeteria.patterns.observer.KitchenDisplay;
import com.gu.cafeteria.patterns.observer.LowStockAlert;
import com.gu.cafeteria.patterns.observer.OrderNotifier;
import com.gu.cafeteria.persistence.DataStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CafeteriaConfig {

  @Value("${cafeteria.data.dir:data}")
  private String dataDir;

  @Bean
  public DataStore dataStore() {
    return new DataStore(dataDir);
  }

  @Bean
  public OrderNotifier orderNotifier() {
    OrderNotifier notifier = new OrderNotifier();
    notifier.addObserver(new KitchenDisplay());
    notifier.addObserver(new CustomerNotification());
    notifier.addObserver(new LowStockAlert());
    return notifier;
  }
}
