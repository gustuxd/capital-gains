package com.nubank.capitalgains.application;

import static org.junit.jupiter.api.Assertions.*;

import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.OperationType;
import com.nubank.capitalgains.domain.model.TaxResult;
import com.nubank.capitalgains.domain.service.CapitalGainsTaxCalculator;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CapitalGainsTaxServiceTest {

  private CapitalGainsTaxService service;

  @BeforeEach
  void setUp() {
    CapitalGainsTaxCalculator calculator = new CapitalGainsTaxCalculator();
    service = new CapitalGainsTaxService(calculator);
  }

  @Test
  void shouldProcessSingleBuyOperation() {
    List<Operation> operations =
        Arrays.asList(new Operation(OperationType.BUY, new BigDecimal("10.00"), 100));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(1, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
  }

  @Test
  void shouldProcessMultipleOperationsSequentially() {
    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 100),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 50),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 50));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(3, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax()); // Buy
    assertEquals(BigDecimal.ZERO, results.get(1).tax()); // Sell under $20k
    assertEquals(BigDecimal.ZERO, results.get(2).tax()); // Sell under $20k
  }

  @Test
  void shouldMaintainPortfolioStateAcrossOperations() {
    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(3, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax()); // Buy
    assertEquals(new BigDecimal("10000.00"), results.get(1).tax()); // Profitable sell
    assertEquals(BigDecimal.ZERO, results.get(2).tax()); // Loss sell
  }

  @Test
  void shouldHandleEmptyOperationsList() {
    List<Operation> operations = Arrays.asList();

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertTrue(results.isEmpty());
  }
}
