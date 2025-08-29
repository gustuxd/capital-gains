package com.nubank.capitalgains.domain.port.input;

import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.TaxResult;
import java.util.List;

/**
 * Primary port defining the main use case for calculating capital gains tax. This interface
 * represents the entry point to the domain logic.
 */
public interface CalculateTaxUseCase {

  /**
   * Calculates taxes for a list of operations. Each operation is processed sequentially,
   * maintaining portfolio state.
   *
   * @param operations the list of operations to process
   * @return a list of tax results, one for each operation
   */
  List<TaxResult> calculateTaxesForOperations(List<Operation> operations);
}
