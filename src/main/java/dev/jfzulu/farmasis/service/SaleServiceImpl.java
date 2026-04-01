package dev.jfzulu.farmasis.service;

import dev.jfzulu.farmasis.entity.Product;
import dev.jfzulu.farmasis.entity.Sale;
import dev.jfzulu.farmasis.entity.SaleItem;
import dev.jfzulu.farmasis.repository.ProductRepository;
import dev.jfzulu.farmasis.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SaleServiceImpl implements SaleService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @Override
    public List<Sale> getSalesByDateRange(LocalDateTime start, LocalDateTime end) {
        return saleRepository.findByDateBetween(start, end);
    }

    @Override
    @Transactional
    public Sale saveSale(Sale sale) {
        // Calculate totals and update inventory
        BigDecimal total = BigDecimal.ZERO;
        
        // If updating an existing sale, we should ideally revert inventory changes first.
        // For simplicity in this iteration, we assume 'saveSale' is mostly used for NEW sales or simple updates.
        // Handling complex updates (changing items) requires more logic (diffing items).
        // Let's assume for now we are creating new sales or updating header info.
        // If items are modified, we need to be careful.
        
        // A safer approach for updates in this simple context:
        // If ID exists, fetch old sale, revert inventory, then proceed as new.
        if (sale.getId() != null) {
            Sale oldSale = getSaleById(sale.getId());
            for (SaleItem item : oldSale.getItems()) {
                Product p = item.getProduct();
                p.setQuantityAvailable(p.getQuantityAvailable() + item.getQuantity());
                productRepository.save(p);
            }
            // Note: This simple logic assumes the 'sale' object passed in has the NEW items.
            // If the 'sale' object is detached and we are merging, we need to be careful.
            // However, with Thymeleaf form binding, we might get a partial object.
            // Let's rely on the controller to pass a fully constructed Sale object.
        }

        for (SaleItem item : sale.getItems()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            // Check stock
            if (product.getQuantityAvailable() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // Update stock
            product.setQuantityAvailable(product.getQuantityAvailable() - item.getQuantity());
            productRepository.save(product);

            // Set item details
            item.setPrice(product.getSalePrice());
            item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            item.setSale(sale);
            
            total = total.add(item.getSubtotal());
        }

        // Apply discount
        if (sale.getDiscount() != null && sale.getDiscount() > 0) {
            BigDecimal discountAmount = total.multiply(BigDecimal.valueOf(sale.getDiscount())).divide(BigDecimal.valueOf(100));
            total = total.subtract(discountAmount);
        }

        sale.setTotal(total);
        if (sale.getDate() == null) {
            sale.setDate(LocalDateTime.now());
        }
        
        return saleRepository.save(sale);
    }

    @Override
    public Sale getSaleById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sale not found for id :: " + id));
    }

    @Override
    @Transactional
    public void deleteSaleById(Long id) {
        Sale sale = getSaleById(id);
        // Revert inventory
        for (SaleItem item : sale.getItems()) {
            Product p = item.getProduct();
            p.setQuantityAvailable(p.getQuantityAvailable() + item.getQuantity());
            productRepository.save(p);
        }
        saleRepository.deleteById(id);
    }
}
