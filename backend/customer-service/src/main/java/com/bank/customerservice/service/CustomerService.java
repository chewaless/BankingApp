package com.bank.customerservice.service;

import com.bank.customerservice.dto.AddressDTO;
import com.bank.customerservice.dto.CustomerDTO;
import com.bank.customerservice.entity.Address;
import com.bank.customerservice.entity.Customer;
import com.bank.customerservice.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Transactional
    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        // Check if customer already exists for this user
        if (customerRepository.existsByUserId(customerDTO.getUserId())) {
            throw new RuntimeException("Customer profile already exists for this user");
        }

        Customer customer = new Customer();
        customer.setUserId(customerDTO.getUserId());
        customer.setCustomerNumber(generateCustomerNumber());
        customer.setFullName(customerDTO.getFullName());
        customer.setDateOfBirth(customerDTO.getDateOfBirth());
        customer.setGender(customerDTO.getGender());
        customer.setNationality(customerDTO.getNationality());
        customer.setOccupation(customerDTO.getOccupation());
        customer.setEmployerName(customerDTO.getEmployerName());
        customer.setAnnualIncome(customerDTO.getAnnualIncome());
        customer.setVerified(false);
        customer.setKycStatus("PENDING");

        // Set address
        if (customerDTO.getAddress() != null) {
            Address address = new Address();
            address.setCustomer(customer);
            address.setStreet(customerDTO.getAddress().getStreet());
            address.setCity(customerDTO.getAddress().getCity());
            address.setState(customerDTO.getAddress().getState());
            address.setZipCode(customerDTO.getAddress().getZipCode());
            address.setCountry(customerDTO.getAddress().getCountry());
            address.setAddressType("PERMANENT");
            customer.setAddress(address);
        }

        Customer savedCustomer = customerRepository.save(customer);
        return convertToDTO(savedCustomer);
    }

    public CustomerDTO getCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));
        return convertToDTO(customer);
    }

    public CustomerDTO getCustomerByUserId(Long userId) {
        Customer customer = customerRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Customer not found for user id: " + userId));
        return convertToDTO(customer);
    }

    public List<CustomerDTO> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();
        return customers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));

        customer.setFullName(customerDTO.getFullName());
        customer.setDateOfBirth(customerDTO.getDateOfBirth());
        customer.setGender(customerDTO.getGender());
        customer.setNationality(customerDTO.getNationality());
        customer.setOccupation(customerDTO.getOccupation());
        customer.setEmployerName(customerDTO.getEmployerName());
        customer.setAnnualIncome(customerDTO.getAnnualIncome());

        // Update address if provided
        if (customerDTO.getAddress() != null) {
            if (customer.getAddress() != null) {
                customer.getAddress().setStreet(customerDTO.getAddress().getStreet());
                customer.getAddress().setCity(customerDTO.getAddress().getCity());
                customer.getAddress().setState(customerDTO.getAddress().getState());
                customer.getAddress().setZipCode(customerDTO.getAddress().getZipCode());
                customer.getAddress().setCountry(customerDTO.getAddress().getCountry());
            } else {
                Address address = new Address();
                address.setCustomer(customer);
                address.setStreet(customerDTO.getAddress().getStreet());
                address.setCity(customerDTO.getAddress().getCity());
                address.setState(customerDTO.getAddress().getState());
                address.setZipCode(customerDTO.getAddress().getZipCode());
                address.setCountry(customerDTO.getAddress().getCountry());
                address.setAddressType("PERMANENT");
                customer.setAddress(address);
            }
        }

        Customer updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }

    @Transactional
    public CustomerDTO verifyCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + customerId));

        customer.setVerified(true);
        customer.setKycStatus("VERIFIED");

        Customer updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }

    private String generateCustomerNumber() {
        String prefix = "CUST";
        Random random = new Random();
        int number = 10000 + random.nextInt(90000);
        String customerNumber = prefix + String.format("%05d", number);

        // Check if customer number already exists
        while (customerRepository.existsByCustomerNumber(customerNumber)) {
            number = 10000 + random.nextInt(90000);
            customerNumber = prefix + String.format("%05d", number);
        }

        return customerNumber;
    }

    private CustomerDTO convertToDTO(Customer customer) {
        CustomerDTO dto = new CustomerDTO();
        dto.setCustomerId(customer.getCustomerId());
        dto.setUserId(customer.getUserId());
        dto.setCustomerNumber(customer.getCustomerNumber());
        dto.setFullName(customer.getFullName());
        dto.setDateOfBirth(customer.getDateOfBirth());
        dto.setGender(customer.getGender());
        dto.setNationality(customer.getNationality());
        dto.setOccupation(customer.getOccupation());
        dto.setEmployerName(customer.getEmployerName());
        dto.setAnnualIncome(customer.getAnnualIncome());
        dto.setVerified(customer.getVerified());
        dto.setKycStatus(customer.getKycStatus());
        dto.setCreatedAt(customer.getCreatedAt());
        dto.setUpdatedAt(customer.getUpdatedAt());

        if (customer.getAddress() != null) {
            AddressDTO addressDTO = new AddressDTO();
            addressDTO.setAddressId(customer.getAddress().getAddressId());
            addressDTO.setStreet(customer.getAddress().getStreet());
            addressDTO.setCity(customer.getAddress().getCity());
            addressDTO.setState(customer.getAddress().getState());
            addressDTO.setZipCode(customer.getAddress().getZipCode());
            addressDTO.setCountry(customer.getAddress().getCountry());
            addressDTO.setAddressType(customer.getAddress().getAddressType());
            dto.setAddress(addressDTO);
        }

        return dto;
    }
}
