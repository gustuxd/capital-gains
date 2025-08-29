package com.nubank.capitalgains.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing a stock operation. Contains the operation type, unit cost, and
 * quantity.
 */
public record Operation(OperationType operation, BigDecimal unitCost, int quantity) {
  /**
   * Constructs a new Operation object.
   *
   * @param operation the operation type
   * @param unitCost the cost per share
   * @param quantity the number of shares
   */
  public Operation {
    Objects.requireNonNull(operation, "Operation type cannot be null");
    Objects.requireNonNull(unitCost, "Unit cost cannot be null");
    if (unitCost.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Unit cost cannot be negative");
    }
    if (quantity <= 0) {
      throw new IllegalArgumentException("Quantity must be positive");
    }
  }

  /**
   * Calculates the total value of the operation (unit cost * quantity).
   *
   * @return the total value of the operation
   */
  public BigDecimal getTotalValue() {
    return unitCost.multiply(BigDecimal.valueOf(quantity));
  }
}
