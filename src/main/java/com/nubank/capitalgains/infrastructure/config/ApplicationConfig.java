package com.nubank.capitalgains.infrastructure.config;

import com.nubank.capitalgains.application.CapitalGainsTaxService;
import com.nubank.capitalgains.domain.port.input.CalculateTaxUseCase;
import com.nubank.capitalgains.domain.port.output.OperationReader;
import com.nubank.capitalgains.domain.port.output.TaxResultWriter;
import com.nubank.capitalgains.domain.service.CapitalGainsTaxCalculator;
import com.nubank.capitalgains.infrastructure.adapter.input.ConsoleInputAdapter;
import com.nubank.capitalgains.infrastructure.adapter.output.ConsoleOutputAdapter;

/**
 * Configuration class responsible for dependency injection and wiring. Creates and configures all
 * components following the hexagonal architecture.
 */
public class ApplicationConfig {

  /**
   * Creates the tax calculator domain service.
   *
   * @return configured CapitalGainsTaxCalculator
   */
  public CapitalGainsTaxCalculator createTaxCalculator() {
    return new CapitalGainsTaxCalculator();
  }

  /**
   * Creates the operation reader adapter.
   *
   * @return configured OperationReader
   */
  public OperationReader createOperationReader() {
    return new ConsoleInputAdapter();
  }

  /**
   * Creates the tax result writer adapter.
   *
   * @return configured TaxResultWriter
   */
  public TaxResultWriter createTaxResultWriter() {
    return new ConsoleOutputAdapter();
  }

  /**
   * Creates the main use case implementation.
   *
   * @return configured CalculateTaxUseCase
   */
  public CalculateTaxUseCase createCalculateTaxUseCase() {
    CapitalGainsTaxCalculator taxCalculator = createTaxCalculator();
    return new CapitalGainsTaxService(taxCalculator);
  }
}
