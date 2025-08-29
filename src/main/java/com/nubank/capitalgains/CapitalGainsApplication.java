package com.nubank.capitalgains;

import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.TaxResult;
import com.nubank.capitalgains.domain.port.input.CalculateTaxUseCase;
import com.nubank.capitalgains.domain.port.output.OperationReader;
import com.nubank.capitalgains.domain.port.output.TaxResultWriter;
import com.nubank.capitalgains.infrastructure.config.ApplicationConfig;
import java.util.List;

/**
 * Main application class that orchestrates the capital gains tax calculation. Entry point for the
 * CLI application following hexagonal architecture.
 */
public class CapitalGainsApplication {

  private final CalculateTaxUseCase calculateTaxUseCase;
  private final OperationReader operationReader;
  private final TaxResultWriter taxResultWriter;

  /**
   * Constructor for CapitalGainsApplication.
   *
   * @param calculateTaxUseCase calculateTaxUseCase
   * @param operationReader operationReader
   * @param taxResultWriter taxResultWriter
   */
  public CapitalGainsApplication(
      CalculateTaxUseCase calculateTaxUseCase,
      OperationReader operationReader,
      TaxResultWriter taxResultWriter) {
    this.calculateTaxUseCase = calculateTaxUseCase;
    this.operationReader = operationReader;
    this.taxResultWriter = taxResultWriter;
  }

  /**
   * Main entry point for the application.
   *
   * @param args command line arguments (not used)
   */
  public static void main(String[] args) {
    ApplicationConfig config = new ApplicationConfig();

    CalculateTaxUseCase calculateTaxUseCase = config.createCalculateTaxUseCase();
    OperationReader operationReader = config.createOperationReader();
    TaxResultWriter taxResultWriter = config.createTaxResultWriter();

    CapitalGainsApplication app =
        new CapitalGainsApplication(calculateTaxUseCase, operationReader, taxResultWriter);

    app.run();
  }

  /** Runs the main application logic. Reads operations, processes them, and writes results. */
  public void run() {
    try {
      List<List<Operation>> allOperationSets = operationReader.readAllOperationSets();

      for (List<Operation> operations : allOperationSets) {
        List<TaxResult> results = calculateTaxUseCase.calculateTaxesForOperations(operations);
        taxResultWriter.writeResults(results);
      }

    } catch (Exception e) {
      System.err.println("Error processing operations: " + e.getMessage());
      System.exit(1);
    }
  }
}
