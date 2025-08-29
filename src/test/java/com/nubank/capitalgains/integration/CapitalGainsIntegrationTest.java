package com.nubank.capitalgains.integration;

import static org.junit.jupiter.api.Assertions.*;

import com.nubank.capitalgains.application.CapitalGainsTaxService;
import com.nubank.capitalgains.domain.model.Operation;
import com.nubank.capitalgains.domain.model.OperationType;
import com.nubank.capitalgains.domain.model.TaxResult;
import com.nubank.capitalgains.domain.service.CapitalGainsTaxCalculator;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration tests that verify the complete scenarios from the documentation. These tests validate
 * the end-to-end behavior of the capital gains tax calculator.
 */
class CapitalGainsIntegrationTest {

  private CapitalGainsTaxService service;

  @BeforeEach
  void setUp() {
    CapitalGainsTaxCalculator calculator = new CapitalGainsTaxCalculator();
    service = new CapitalGainsTaxService(calculator);
  }

  @Test
  void testCase1_SmallOperationsUnder20k() {
    // Case #1: [{"operation":"buy", "unit-cost":10.00, "quantity": 100 },
    //          {"operation":"sell", "unit-cost":15.00, "quantity": 50 },
    //          {"operation":"sell", "unit-cost":15.00, "quantity": 50 }]
    // Expected: [{"tax": 0.0},{"tax": 0.0},{"tax": 0.0}]

    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 100),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 50),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 50));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(3, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
    assertEquals(BigDecimal.ZERO, results.get(1).tax());
    assertEquals(BigDecimal.ZERO, results.get(2).tax());
  }

  @Test
  void testCase2_ProfitableSellWithLoss() {
    // Case #2: [{"operation":"buy", "unit-cost":10.00, "quantity": 10000 },
    //          {"operation":"sell", "unit-cost":20.00, "quantity": 5000 },
    //          {"operation":"sell", "unit-cost":5.00, "quantity": 5000 }]
    // Expected: [{"tax": 0.0},{"tax": 10000.0},{"tax": 0.0}]

    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(3, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
    assertEquals(new BigDecimal("10000.00"), results.get(1).tax());
    assertEquals(BigDecimal.ZERO, results.get(2).tax());
  }

  @Test
  void testCase3_LossDeductionFromFutureProfit() {
    // Case #3: [{"operation":"buy", "unit-cost":10.00, "quantity": 10000 },
    //          {"operation":"sell", "unit-cost":5.00, "quantity": 5000 },
    //          {"operation":"sell", "unit-cost":20.00, "quantity": 3000 }]
    // Expected: [{"tax": 0.0},{"tax": 0.0},{"tax": 1000.0}]

    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("5.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 3000));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(3, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
    assertEquals(BigDecimal.ZERO, results.get(1).tax());
    assertEquals(new BigDecimal("1000.00"), results.get(2).tax());
  }

  @Test
  void testCase4_WeightedAverageCalculation() {
    // Case #4: [{"operation":"buy", "unit-cost":10.00, "quantity": 10000 },
    //          {"operation":"buy", "unit-cost":25.00, "quantity": 5000 },
    //          {"operation":"sell", "unit-cost":15.00, "quantity": 10000 }]
    // Expected: [{"tax": 0.0},{"tax": 0.0},{"tax": 0.0}]

    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.BUY, new BigDecimal("25.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 10000));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(3, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
    assertEquals(BigDecimal.ZERO, results.get(1).tax());
    assertEquals(BigDecimal.ZERO, results.get(2).tax());
  }

  @Test
  void testCase5_WeightedAverageWithProfit() {
    // Case #5: [{"operation":"buy", "unit-cost":10.00, "quantity": 10000 },
    //          {"operation":"buy", "unit-cost":25.00, "quantity": 5000 },
    //          {"operation":"sell", "unit-cost":15.00, "quantity": 10000 },
    //          {"operation":"sell", "unit-cost":25.00, "quantity": 5000 }]
    // Expected: [{"tax": 0.0},{"tax": 0.0},{"tax": 0.0},{"tax": 10000.0}]

    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.BUY, new BigDecimal("25.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("25.00"), 5000));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(4, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
    assertEquals(BigDecimal.ZERO, results.get(1).tax());
    assertEquals(BigDecimal.ZERO, results.get(2).tax());
    assertEquals(new BigDecimal("10000.00"), results.get(3).tax());
  }

  @Test
  void testCase6_ComplexLossCarryforward() {
    // Case #6: [{"operation":"buy", "unit-cost":10.00, "quantity": 10000 },
    //          {"operation":"sell", "unit-cost":2.00, "quantity": 5000 },
    //          {"operation":"sell", "unit-cost":20.00, "quantity": 2000 },
    //          {"operation":"sell", "unit-cost":20.00, "quantity": 2000 },
    //          {"operation":"sell", "unit-cost":25.00, "quantity": 1000 }]
    // Expected: [{"tax": 0.0},{"tax": 0.0},{"tax": 0.0},{"tax": 0.0},{"tax": 3000.0}]

    List<Operation> operations =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("2.00"), 5000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 2000),
            new Operation(OperationType.SELL, new BigDecimal("25.00"), 1000));

    List<TaxResult> results = service.calculateTaxesForOperations(operations);

    assertEquals(5, results.size());
    assertEquals(BigDecimal.ZERO, results.get(0).tax());
    assertEquals(BigDecimal.ZERO, results.get(1).tax());
    assertEquals(new BigDecimal("0.00"), results.get(2).tax());
    assertEquals(new BigDecimal("0.00"), results.get(3).tax());
    assertEquals(new BigDecimal("3000.00"), results.get(4).tax());
  }

  @Test
  void testIndependentSimulations() {
    // Test that each operation list is processed independently

    // First simulation
    List<Operation> operations1 =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 100),
            new Operation(OperationType.SELL, new BigDecimal("15.00"), 50));

    // Second simulation
    List<Operation> operations2 =
        Arrays.asList(
            new Operation(OperationType.BUY, new BigDecimal("10.00"), 10000),
            new Operation(OperationType.SELL, new BigDecimal("20.00"), 5000));

    List<TaxResult> results1 = service.calculateTaxesForOperations(operations1);
    List<TaxResult> results2 = service.calculateTaxesForOperations(operations2);

    // First simulation: small operations, no tax
    assertEquals(2, results1.size());
    assertEquals(BigDecimal.ZERO, results1.get(0).tax());
    assertEquals(BigDecimal.ZERO, results1.get(1).tax());

    // Second simulation: large operation, should have tax
    assertEquals(2, results2.size());
    assertEquals(BigDecimal.ZERO, results2.get(0).tax());
    assertEquals(new BigDecimal("10000.00"), results2.get(1).tax());
  }
}
