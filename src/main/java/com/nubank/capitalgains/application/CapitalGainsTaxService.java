package com.nubank.capitalgains.application;

import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.Portfolio;
import com.nubank.capitalgains.domain.model.TaxResult;
import com.nubank.capitalgains.domain.port.input.CalculateTaxUseCase;
import com.nubank.capitalgains.domain.service.CapitalGainsTaxCalculator;
import java.util.ArrayList;
import java.util.List;

/** Application service that implements the CalculateTaxUseCase. Maintains the portfolio state. */
public class CapitalGainsTaxService implements CalculateTaxUseCase {

  private final CapitalGainsTaxCalculator taxCalculator;

  /** Creates a new instance of CapitalGainsTaxService. */
  public CapitalGainsTaxService(CapitalGainsTaxCalculator taxCalculator) {
    this.taxCalculator = taxCalculator;
  }

  @Override
  public List<TaxResult> calculateTaxesForOperations(List<Operation> operations) {
    Portfolio portfolio = new Portfolio();
    List<TaxResult> results = new ArrayList<>();

    for (Operation operation : operations) {
      TaxResult result = taxCalculator.calculateTax(operation, portfolio);
      results.add(result);
    }

    return results;
  }
}
