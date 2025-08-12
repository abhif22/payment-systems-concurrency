package io.github.abhif22.fintech.demo.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.Data;

@Data
@Entity
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    // Version field for optimistic locking
    @Version
    private Long version;

    @Column(nullable = false, length = 3) // ISO 4217 currency code (e.g., "USD", "INR")
    private String currencyCode;

    private String ownerName;

    public Account() {
    }

    public Account(BigDecimal balance) {
        this.balance = balance.setScale(4, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    // Constructors, getters, setters

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        if (balance == null)
            throw new IllegalArgumentException("Balance cannot be null");
        balance = balance.setScale(4, RoundingMode.HALF_UP);
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.balance = balance;
    }

    public void debit(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        balance = balance.subtract(amount).setScale(4, RoundingMode.HALF_UP);
    }

    public void credit(BigDecimal amount) {
        balance = balance.add(amount).setScale(4, RoundingMode.HALF_UP);
    }

    public Currency getCurrency() {
        return Currency.getInstance(currencyCode);
    }

    public void setCurrency(Currency currency) {
        this.currencyCode = currency.getCurrencyCode();
    }
}
