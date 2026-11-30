package com.example.demo.controller;

import com.example.demo.domain.Customer;
import com.example.demo.domain.Loan;
import com.example.demo.domain.LogIn;
import com.example.demo.service.CustomerService;
import com.example.demo.service.LogInService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {
    
    private final CustomerService customerService;
    private final LogInService logInService;

    //Creates a new customer
    @PostMapping ("/api/customer")
    public ResponseEntity<Customer>  create(@Valid @RequestBody Customer customer) {
        return new ResponseEntity<>(customerService.create(customer), HttpStatus.CREATED);
    }

    //Gets a customer record based on the customer id
    @GetMapping ("/api/customer/{id}")
    public Customer getCustomer(@PathVariable Long id){
        return customerService.getCustomerById(id);
    }

    //Updates customer information
    @PatchMapping ("/api/customer/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customer){
        return ResponseEntity.ok(customerService.update(id, customer));
    }

    //Updates the customer's Password
    @PatchMapping ("/api/customer/password/{id}")
    public ResponseEntity<String> updatePassword(@PathVariable Long id, @RequestBody LogIn logIn){
        logInService.updatePassword(id, logIn.getPassword());
        return ResponseEntity.ok("Password updated successfully");
    }

    //Gets loan record based on customer id
    @GetMapping("/api/customer/{id}/loans")
    public List<Loan> getLoans(@PathVariable Long id) {
        return customerService.getLoansByCustomerId(id);
    }
}
