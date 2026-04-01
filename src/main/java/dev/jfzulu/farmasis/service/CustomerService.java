package dev.jfzulu.farmasis.service;

import dev.jfzulu.farmasis.entity.Customer;
import java.util.List;

public interface CustomerService {
    List<Customer> getAllCustomers();
    void saveCustomer(Customer customer);
    Customer getCustomerById(Long id);
    void deleteCustomerById(Long id);
}
