package io.github.abhif22.fintech.demo.service;

import java.math.BigDecimal;
import java.util.Currency;

import org.springframework.stereotype.Service;

import io.github.abhif22.fintech.demo.entity.Account;
import io.github.abhif22.fintech.demo.repository.AccountRepository;
import io.github.abhif22.fintech.demo.util.CurrencyConverter;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferServiceOptimistic {

    private final AccountRepository accountRepository;
    private final CurrencyConverter currencyConversionService;

    private static final int MAX_RETRIES = 3;

    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount, String targetCurrency) {
        int attempt = 0;
        while (attempt < MAX_RETRIES) {
            attempt++;
            try {
                executeTransfer(fromAccountId, toAccountId, amount, targetCurrency);
                return;
            } catch (OptimisticLockException e) {
                if (attempt >= MAX_RETRIES) {
                    throw new TransferFailedException("Failed to transfer after " + MAX_RETRIES + " retries", e);
                }
            }
        }
    }

    @Transactional
    protected void executeTransfer(Long fromAccountId, Long toAccountId, BigDecimal amount, String targetCurrency) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new EntityNotFoundException("Source account not found"));
        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new EntityNotFoundException("Target account not found"));

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds");
        }

        BigDecimal convertedAmount = currencyConversionService.convert(
                amount,
                fromAccount.getCurrency(),
                Currency.getInstance(targetCurrency));

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(convertedAmount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }
}
