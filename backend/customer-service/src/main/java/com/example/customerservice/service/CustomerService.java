package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.exception.ResourceNotFoundException;
import com.example.customerservice.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getPoints()
        );
    }

    private Customer findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng: " + id));
    }

    public List<CustomerResponse> getAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CustomerResponse> search(String keyword) {
        String normalized = keyword != null ? keyword.trim().toLowerCase() : "";
        return repository.findAll().stream()
                .filter(c -> normalized.isEmpty()
                        || (c.getFullName() != null && c.getFullName().toLowerCase().contains(normalized))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(normalized))
                        || (c.getPhone() != null && c.getPhone().toLowerCase().contains(normalized)))
                .map(this::toResponse)
                .toList();
    }

    public CustomerResponse getById(Long id) {
        return toResponse(findEntityById(id));
    }

    public CustomerResponse create(CustomerRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email khách hàng đã tồn tại");
        }
        Customer customer = new Customer();
        copyFields(customer, request);
        return toResponse(repository.save(customer));
    }

    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = findEntityById(id);
        if (!customer.getEmail().equalsIgnoreCase(request.email()) && repository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email khách hàng đã tồn tại");
        }
        copyFields(customer, request);
        return toResponse(repository.save(customer));
    }

    private void copyFields(Customer customer, CustomerRequest request) {
        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setAddress(request.address());
        customer.setPoints(request.points() != null ? request.points() : 0);
    }

    public void delete(Long id) {
        Customer customer = findEntityById(id);
        repository.delete(customer);
    }
}
