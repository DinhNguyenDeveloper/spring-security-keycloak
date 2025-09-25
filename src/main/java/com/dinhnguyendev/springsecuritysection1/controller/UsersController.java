package com.dinhnguyendev.springsecuritysection1.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dinhnguyendev.springsecuritysection1.repository.CustomerRepository;

@RestController
public class UsersController {

    @Autowired
    private CustomerRepository customerRepository;




    @GetMapping("user")
    public String getUser() {
        return "get User successfully!!!";
    }

}
