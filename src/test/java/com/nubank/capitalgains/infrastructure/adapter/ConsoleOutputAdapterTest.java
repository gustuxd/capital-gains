package com.nubank.capitalgains.infrastructure.adapter;

import static org.junit.jupiter.api.Assertions.*;

import com.nubank.capitalgains.domain.model.TaxResult;
import com.nubank.capitalgains.infrastructure.adapter.output.ConsoleOutputAdapter;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsoleOutputAdapterTest {

  private ConsoleOutputAdapter adapter;
  private ByteArrayOutputStream outputStream;
  private PrintStream originalOut;

  @BeforeEach
  void setUp() {
    adapter = new ConsoleOutputAdapter();
    outputStream = new ByteArrayOutputStream();
    originalOut = System.out;
    System.setOut(new PrintStream(outputStream));
  }

  @AfterEach
  void tearDown() {
    System.setOut(originalOut);
  }

  @Test
  void shouldWriteSingleTaxResult() {
    List<TaxResult> results = List.of(new TaxResult(BigDecimal.ZERO));

    adapter.writeResults(results);

    String output = outputStream.toString().trim();
    assertEquals("[{\"tax\":0.0}]", output);
  }

  @Test
  void shouldWriteMultipleTaxResults() {
    List<TaxResult> results =
        Arrays.asList(
            new TaxResult(BigDecimal.ZERO),
            new TaxResult(new BigDecimal("10000.0")),
            new TaxResult(BigDecimal.ZERO));

    adapter.writeResults(results);

    String output = outputStream.toString().trim();
    assertEquals("[{\"tax\":0.0},{\"tax\":10000.0},{\"tax\":0.0}]", output);
  }

  @Test
  void shouldWriteEmptyResults() {
    List<TaxResult> results = Arrays.asList();

    adapter.writeResults(results);

    String output = outputStream.toString().trim();
    assertEquals("[]", output);
  }

  @Test
  void shouldFormatDecimalValues() {
    List<TaxResult> results =
        Arrays.asList(
            new TaxResult(new BigDecimal("1000.50")), new TaxResult(new BigDecimal("3000.0")));

    adapter.writeResults(results);

    String output = outputStream.toString().trim();
    assertEquals("[{\"tax\":1000.5},{\"tax\":3000.0}]", output);
  }
}
