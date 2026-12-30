package com.mrrisk;

import com.mrrisk.db.entities.Customer;
import com.mrrisk.db.entities.StockMarketData;
import com.mrrisk.db.repositories.CustomerRepository;
import com.mrrisk.db.repositories.StockMarketDataRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class AppDataLoader {

    private final StockMarketDataRepository repository;
    private final CustomerRepository customerRepository;

    public AppDataLoader(StockMarketDataRepository repository, CustomerRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        StockMarketData stock1 = new StockMarketData("RELIANCE", "Reliance Industries Ltd.", "BUY", new BigDecimal("1280.00"), new BigDecimal("12.00"), new BigDecimal("9.00"), "STRONG", "LARGE_CAP", new BigDecimal("17300000000000"), "INR", LocalDateTime.now());
        StockMarketData stock2 = new StockMarketData("TATAELXSI", "Tata Elxsi Pvt. Ltd.", "HOLD", new BigDecimal("3689.00"), new BigDecimal("2.00"), new BigDecimal("13.00"), "WEAK", "MID_CAP", new BigDecimal("18000000000"), "INR", LocalDateTime.now());

        List<StockMarketData> stockMarketDataList = List.of(stock1, stock2);

        repository.saveAll(stockMarketDataList);

        Customer customerKeshav = new Customer(1, "KESHAV", "HOME",
                new BigDecimal("5446780.00"), new BigDecimal("8.2"), 120, new BigDecimal("52000.00"), null, null);

        customerRepository.save(customerKeshav);
    }
}
