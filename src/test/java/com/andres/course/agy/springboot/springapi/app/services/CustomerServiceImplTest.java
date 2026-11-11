package com.andres.course.agy.springboot.springapi.app.services;

import com.andres.course.agy.springboot.springapi.app.dto.CustomerDto;
import com.andres.course.agy.springboot.springapi.app.exceptions.EmailAlreadyExistsException;
import com.andres.course.agy.springboot.springapi.app.mappers.CustomerMapper;
import com.andres.course.agy.springboot.springapi.app.models.Customer;
import com.andres.course.agy.springboot.springapi.app.repositories.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerMapper customerMapper;
    private CustomerServiceImpl customerService;

    @BeforeEach
    void setUp() {
        customerMapper = new CustomerMapper();
        customerService = new CustomerServiceImpl(customerRepository, customerMapper);
    }

    @Test
    void testSaveDuplicateEmailThrowsException() {
        CustomerDto dto = new CustomerDto(null, "John", "Doe", "john@example.com", "123456");
        when(customerRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(new Customer(1L, "Existing", "User", "john@example.com", "111")));

        assertThrows(EmailAlreadyExistsException.class, () -> customerService.save(dto));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void testUpdateDuplicateEmailThrowsException() {
        Customer existingInDb = new Customer(1L, "John", "Doe", "john@example.com", "123456");
        Customer otherCustomer = new Customer(2L, "Jane", "Doe", "taken@example.com", "654321");

        CustomerDto updateDto = new CustomerDto(1L, "John", "Updated", "taken@example.com", "123456");

        when(customerRepository.findById(1L)).thenReturn(Optional.of(existingInDb));
        when(customerRepository.findByEmail("taken@example.com")).thenReturn(Optional.of(otherCustomer));

        assertThrows(EmailAlreadyExistsException.class, () -> customerService.update(1L, updateDto));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void testFindByEmailFound() {
        Customer customer = new Customer(1L, "John", "Doe", "john@example.com", "123456");
        when(customerRepository.findByEmail("john@example.com")).thenReturn(Optional.of(customer));

        Optional<CustomerDto> result = customerService.findByEmail("john@example.com");

        assertTrue(result.isPresent());
        assertEquals("john@example.com", result.get().email());
    }

    @Test
    void testFindByEmailNotFound() {
        when(customerRepository.findByEmail("none@example.com")).thenReturn(Optional.empty());

        Optional<CustomerDto> result = customerService.findByEmail("none@example.com");

        assertTrue(result.isEmpty());
    }
}
