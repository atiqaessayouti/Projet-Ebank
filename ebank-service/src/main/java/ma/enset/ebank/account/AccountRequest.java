package ma.enset.ebank.account;

import java.math.BigDecimal;
 import jakarta.validation.constraints.*;
 public record AccountRequest(@NotNull @DecimalMin("0.00") @Digits(integer=17,fraction=2) BigDecimal balance,@NotNull AccountType type,@NotNull @Positive Long customerId) {}