package com.nubank.capitalgains.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing the result of a tax calculation. Contains the tax amount to be paid for
 * a specific operation.
 */
public record TaxResult(BigDecimal tax) {
  /**
   * Creates a new TaxResult.
   *
   * @param tax the tax amount
   */
  public TaxResult {
    Objects.requireNonNull(tax, "Tax cannot be null");
    if (tax.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Tax cannot be negative");
    }
  }

  /**
   * Creates a TaxResult with zero tax.
   *
   * @return a TaxResult with tax value of 0.0
   */
  public static TaxResult noTax() {
    return new TaxResult(BigDecimal.ZERO);
  }
}
