package com.mrrisk.repository;

import com.mrrisk.model.StockMarketData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMarketDataRepository extends JpaRepository<StockMarketData, String> { }
