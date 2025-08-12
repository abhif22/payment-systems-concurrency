package io.github.abhif22.fintech.demo.service;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import io.github.abhif22.fintech.demo.entity.Account;
import io.github.abhif22.fintech.demo.repository.AccountRepository;
import io.github.abhif22.fintech.demo.util.CurrencyConverter;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferServiceDistributedLock {
    private final AccountRepository accountRepository;
    private final CurrencyConverter currencyConverter;
    private final RedissonClient redissonClient;

    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        String lockKey = "lock:account:" + fromId + ":" + toId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                Account from = accountRepository.findById(fromId)
                        .orElseThrow(() -> new RuntimeException("From account not found"));
                Account to = accountRepository.findById(toId)
                        .orElseThrow(() -> new RuntimeException("To account not found"));

                if (from.getBalance().compareTo(amount) < 0) {
                    throw new RuntimeException("Insufficient funds");
                }

                from.setBalance(from.getBalance().subtract(amount));
                BigDecimal converted = currencyConverter.convert(amount, from.getCurrency(), to.getCurrency());
                to.setBalance(to.getBalance().add(converted));

                accountRepository.save(from);
                accountRepository.save(to);
            } else {
                throw new RuntimeException("Could not acquire lock");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Lock interrupted");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
