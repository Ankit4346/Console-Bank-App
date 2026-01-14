package repository;

import domain.Account;
import domain.Customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerRepository {

    private final Map<String, Customer> customers=new HashMap<>();

    public void save(Customer customer) {
        customers.put(customer.getId(), customer);
    }

    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }
}
