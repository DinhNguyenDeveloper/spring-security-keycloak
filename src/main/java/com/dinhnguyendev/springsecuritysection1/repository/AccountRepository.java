package com.dinhnguyendev.springsecuritysection1.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dinhnguyendev.springsecuritysection1.model.AccountEntity;
import com.dinhnguyendev.springsecuritysection1.model.CustomerEntity;

@Repository
public interface AccountRepository extends CrudRepository<AccountEntity, Long> {

    AccountEntity findByCustomerId(Long id);
}
