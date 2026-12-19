package com.mrrisk.controller;

import com.mrrisk.model.Customer;
import com.mrrisk.model.StockMarketData;
import com.mrrisk.repository.CustomerRepository;
import com.mrrisk.repository.StockMarketDataRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping
public class AppDataController {
    private final StockMarketDataRepository repository;
    private final CustomerRepository customerRepository;

    public AppDataController(StockMarketDataRepository repository, CustomerRepository customerRepository) {
        this.repository = repository;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/stocks/init-data")
    public String loadStockInitData(){
        StockMarketData stock1 = new StockMarketData("RELIANCE", "Reliance Industries Ltd.", "BUY", new BigDecimal("1280.00"), new BigDecimal("12.00"), new BigDecimal("9.00"), "STRONG", "LARGE_CAP", new BigDecimal("17300000000000"), "INR", LocalDateTime.now());
        StockMarketData stock2 = new StockMarketData("TATAELXSI", "Tata Elxsi Pvt. Ltd.", "HOLD", new BigDecimal("3689.00"), new BigDecimal("2.00"), new BigDecimal("13.00"), "WEAK", "MID_CAP", new BigDecimal("18000000000"), "INR", LocalDateTime.now());

        List<StockMarketData> stockMarketDataList = List.of(stock1, stock2);

        repository.saveAll(stockMarketDataList);

        return "Stock Data Loaded";
    }

    @GetMapping("/stocks")
    public List<StockMarketData> list() { return repository.findAll(); }

    @GetMapping("/customers/init-data")
    public String loadCustomerInitData(){
        Customer customerKeshav = new Customer(1, "KESHAV", "HOME",
                new BigDecimal("5446780.00"), new BigDecimal("8.2"), 120, new BigDecimal("52000.00"), null, null);

        customerRepository.save(customerKeshav);
        return "Customer Data saved";
    }

    @GetMapping("/customers")
    public List<Customer> allCustomers(){
        return customerRepository.findAll();
    }

}
