package com.oga.sc.testpj.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import com.oga.sc.testpj.common.FileConstants;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;

import jakarta.validation.constraints.NotNull;

@Component
@Validated
public class DelimitedFileConverter {

  public <T> List<T> load(
      @NotNull Path filePath,
      char separator,
      @NotNull Charset charset,
      @NotNull Class<T> type) throws IOException {
    try (BufferedReader reader = Files.newBufferedReader(filePath, charset)) {
      return new CsvToBeanBuilder<T>(reader)
          .withSeparator(separator)
          .withType(type)
          .build()
          .parse();
    }
  }

  public <T> void write(
      @NotNull Path filePath,
      char separator,
      @NotNull Charset charset,
      char quotChar,
      @NotNull List<T> dtoList,
      @NotNull Class<T> type) throws IOException,
      CsvDataTypeMismatchException,
      CsvRequiredFieldEmptyException {
    try (BufferedWriter writer = Files.newBufferedWriter(filePath, charset)) {
      StatefulBeanToCsv<T> beanToCsv = new StatefulBeanToCsvBuilder<T>(writer)
          .withSeparator(separator)
          .withQuotechar(quotChar)
          .withLineEnd(FileConstants.LINE_END_CRLF)
          .build();

      beanToCsv.write(dtoList);
    }
  }

}
