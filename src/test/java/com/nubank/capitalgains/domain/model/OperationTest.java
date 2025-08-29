package com.nubank.capitalgains.domain.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OperationTest {

  @Test
  void shouldCreateValidOperation() {
    Operation operation = new Operation(OperationType.BUY, new BigDecimal("10.00"), 100);

    assertEquals(OperationType.BUY, operation.operation());
    assertEquals(new BigDecimal("10.00"), operation.unitCost());
    assertEquals(100, operation.quantity());
  }

  @Test
  void shouldCalculateTotalValue() {
    Operation operation = new Operation(OperationType.BUY, new BigDecimal("15.50"), 200);

    BigDecimal expectedTotal = new BigDecimal("3100.00");
    assertEquals(expectedTotal, operation.getTotalValue());
  }

  @Test
  void shouldThrowExceptionForNullOperationType() {
    assertThrows(
        NullPointerException.class, () -> new Operation(null, new BigDecimal("10.00"), 100));
  }

  @Test
  void shouldThrowExceptionForNullUnitCost() {
    assertThrows(NullPointerException.class, () -> new Operation(OperationType.BUY, null, 100));
  }

  @Test
  void shouldThrowExceptionForNegativeUnitCost() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Operation(OperationType.BUY, new BigDecimal("-10.00"), 100));
  }

  @Test
  void shouldThrowExceptionForZeroQuantity() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Operation(OperationType.BUY, new BigDecimal("10.00"), 0));
  }

  @Test
  void shouldThrowExceptionForNegativeQuantity() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Operation(OperationType.BUY, new BigDecimal("10.00"), -100));
  }
}
