package com.mrrisk.db.repositories;

import com.mrrisk.db.entities.StockMarketData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMarketDataRepository extends JpaRepository<StockMarketData, String> { }
