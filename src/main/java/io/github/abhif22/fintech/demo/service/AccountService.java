package io.github.abhif22.fintech.demo.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.abhif22.fintech.demo.dto.AccountCreateRequest;
import io.github.abhif22.fintech.demo.entity.Account;
import io.github.abhif22.fintech.demo.repository.AccountRepository;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Transactional
    public void addBalance(Long accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountId));
        return account.getBalance();
    }

    public Account createAccount(AccountCreateRequest request) {
        Account account = new Account();
        account.setOwnerName(request.getOwnerName());
        account.setCurrencyCode(request.getCurrency());
        account.setBalance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO);
        return accountRepository.save(account);
    }

}