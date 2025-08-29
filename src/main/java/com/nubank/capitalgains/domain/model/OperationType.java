package com.nubank.capitalgains.domain.model;

/** Enum representing the type of stock operation. */
public enum OperationType {
  BUY("buy"),
  SELL("sell");

  private final String value;

  OperationType(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  /** Converts a string value to an OperationType enum. */
  public static OperationType fromString(String value) {
    for (OperationType type : OperationType.values()) {
      if (type.value.equalsIgnoreCase(value)) {
        return type;
      }
    }
    throw new IllegalArgumentException("Unknown operation type: " + value);
  }
}
