package com.dinhnguyendev.springsecuritysection1.controller;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dinhnguyendev.springsecuritysection1.model.AccountEntity;
import com.dinhnguyendev.springsecuritysection1.model.CustomerEntity;
import com.dinhnguyendev.springsecuritysection1.repository.AccountRepository;
import com.dinhnguyendev.springsecuritysection1.repository.CustomerRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AccountController {

    private final AccountRepository accountRepository;

    private final CustomerRepository customerRepository;

    @GetMapping("/myAccount")
    public AccountEntity getMyAccount(@RequestParam String email) {
        Optional<CustomerEntity> customerEntity = this.customerRepository.findByEmail(email);
        if (customerEntity.isPresent()) {
            AccountEntity accountEntity=  this.accountRepository.findByCustomerId(customerEntity.get().getId());
            return Objects.nonNull(accountEntity) ? accountEntity : null;
        } else {
            return null;
        }
    }
}
