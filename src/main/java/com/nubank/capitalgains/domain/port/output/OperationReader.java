package com.nubank.capitalgains.domain.port.output;

import com.nubank.capitalgains.domain.model.Operation;
import java.util.List;

/**
 * Secondary port for reading operations from external sources. This interface defines the contract
 * for input adapters.
 */
public interface OperationReader {

  /**
   * Reads all operation sets from the input source. Each list represents an independent simulation.
   *
   * @return a list of operation lists, where each inner list is a simulation
   */
  List<List<Operation>> readAllOperationSets();
}
