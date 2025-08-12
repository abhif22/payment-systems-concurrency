package io.github.abhif22.fintech.demo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
// Removed incorrect NotNull import
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for creating a new account.
 */

@Data
public class AccountCreateRequest {

    @NotBlank(message = "Owner name is mandatory")
    private String ownerName;

    @NotBlank(message = "Currency is mandatory")
    private String currency;

    @NotNull(message = "Initial balance is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Initial balance must be non-negative")
    private BigDecimal initialBalance;

}
