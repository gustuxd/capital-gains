package com.nubank.capitalgains.domain.port.output;

import com.nubank.capitalgains.domain.model.TaxResult;
import java.util.List;

/**
 * Secondary port for writing tax results to external destinations. This interface defines the
 * contract for output adapters.
 */
public interface TaxResultWriter {

  /**
   * Writes the tax results to the output destination.
   *
   * @param results the list of tax results to write
   */
  void writeResults(List<TaxResult> results);
}
