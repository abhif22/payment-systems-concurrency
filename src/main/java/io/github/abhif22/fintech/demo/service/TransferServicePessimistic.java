package io.github.abhif22.fintech.demo.service;

import java.math.BigDecimal;
import java.util.Currency;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.abhif22.fintech.demo.entity.Account;
import io.github.abhif22.fintech.demo.repository.AccountRepository;
import io.github.abhif22.fintech.demo.util.CurrencyConverter;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferServicePessimistic {
    private final AccountRepository accountRepository;
    private final CurrencyConverter conversionService;

    /**
     * Pessimistic transfer: locks rows (FOR UPDATE) in consistent order to avoid
     * deadlocks.
     * This method assumes the accountRepository.findByIdForUpdate(...) returns
     * Optional<Account>.
     * Ensure transaction timeout to avoid long locks
     * We can set db-level isolation to SERIALIZABLE if needed, but it may
     * impact performance.
     */
    @Transactional(rollbackFor = Exception.class, timeout = 10)
    public void transfer(Long fromId, Long toId, BigDecimal amount, String targetCurrencyCode) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("From and To accounts must differ");
        }

        // Ensure consistent lock ordering by numeric id to avoid deadlocks
        Long firstLockId = fromId < toId ? fromId : toId;
        Long secondLockId = fromId < toId ? toId : fromId;

        Account firstLocked = accountRepository.findByIdForUpdate(firstLockId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + firstLockId));
        Account secondLocked = accountRepository.findByIdForUpdate(secondLockId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + secondLockId));

        // Map locked rows back to source/target
        Account fromAccount = firstLocked.getId().equals(fromId) ? firstLocked : secondLocked;
        Account toAccount = firstLocked.getId().equals(fromId) ? secondLocked : firstLocked;

        // Currency conversion: convert source amount into target currency amount
        BigDecimal convertedAmount = conversionService.convert(amount, fromAccount.getCurrency(),
                Currency.getInstance(targetCurrencyCode));

        // Check funds on source (in its currency)
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in account: " + fromId);
        }

        // Set balances (setBalance approach)
        BigDecimal newFromBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal newToBalance = toAccount.getBalance().add(convertedAmount);

        fromAccount.setBalance(newFromBalance);
        toAccount.setBalance(newToBalance);

        // Persist - within same transaction, locks held until commit
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }
}
