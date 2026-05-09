package com.unibe.customers.service;

import com.unibe.customers.dto.CustomerRequestDTO;
import com.unibe.customers.dto.CustomerResponseDTO;
import java.util.List;
import java.util.UUID;

public interface CustomerService {
    List<CustomerResponseDTO> findAll();

    CustomerResponseDTO findById(UUID id);

    CustomerResponseDTO create(CustomerRequestDTO request);
}
