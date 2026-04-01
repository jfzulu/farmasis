package dev.jfzulu.farmasis.controller;

import dev.jfzulu.farmasis.entity.Product;
import dev.jfzulu.farmasis.entity.Sale;
import dev.jfzulu.farmasis.entity.SaleItem;
import dev.jfzulu.farmasis.service.CustomerService;
import dev.jfzulu.farmasis.service.ProductService;
import dev.jfzulu.farmasis.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

@Controller
@RequestMapping("/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private ProductService productService;

    @GetMapping
    public String viewHomePage(Model model, 
                               @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                               @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate != null && endDate != null) {
            model.addAttribute("listSales", saleService.getSalesByDateRange(startDate.atStartOfDay(), endDate.atTime(LocalTime.MAX)));
        } else {
            model.addAttribute("listSales", saleService.getAllSales());
        }
        return "sale/list";
    }

    @GetMapping("/new")
    public String showNewSaleForm(Model model) {
        Sale sale = new Sale();
        // Initialize with one empty item
        sale.getItems().add(new SaleItem());
        model.addAttribute("sale", sale);
        model.addAttribute("listCustomers", customerService.getAllCustomers());
        model.addAttribute("listProducts", productService.getAllProducts());
        return "sale/form";
    }

    @PostMapping("/save")
    public String saveSale(@ModelAttribute("sale") Sale sale) {
        // Filter out empty items (e.g. if user added a row but didn't select product)
        sale.getItems().removeIf(item -> item.getProduct() == null || item.getQuantity() == null || item.getQuantity() <= 0);
        
        try {
            saleService.saveSale(sale);
        } catch (RuntimeException e) {
            // Handle error (e.g. insufficient stock)
            // For now, just redirect with error param (simple handling)
            return "redirect:/sales/new?error=" + e.getMessage();
        }
        return "redirect:/sales";
    }

    @GetMapping("/view/{id}")
    public String viewSale(@PathVariable(value = "id") Long id, Model model) {
        Sale sale = saleService.getSaleById(id);
        model.addAttribute("sale", sale);
        return "sale/view";
    }

    @GetMapping("/delete/{id}")
    public String deleteSale(@PathVariable(value = "id") Long id) {
        this.saleService.deleteSaleById(id);
        return "redirect:/sales";
    }
    
    // Helper to add a row dynamically (requires JS or a specific endpoint to return a fragment)
    // For simplicity, we will handle dynamic rows with client-side JS in the template.
}
