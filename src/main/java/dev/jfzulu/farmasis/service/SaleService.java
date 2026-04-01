package dev.jfzulu.farmasis.service;

import dev.jfzulu.farmasis.entity.Sale;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleService {
    List<Sale> getAllSales();
    List<Sale> getSalesByDateRange(LocalDateTime start, LocalDateTime end);
    Sale saveSale(Sale sale);
    Sale getSaleById(Long id);
    void deleteSaleById(Long id);
}
