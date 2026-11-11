package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.CustomerDto;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    List<CustomerDto> findAll();

    Optional<CustomerDto> findById(Long id);

    Optional<CustomerDto> findByEmail(String email);

    CustomerDto save(CustomerDto customerDto);

    Optional<CustomerDto> update(Long id, CustomerDto customerDto);

    Optional<CustomerDto> delete(Long id);
}
