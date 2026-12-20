package com.oga.sc.testpj.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.oga.sc.testpj.common.FileConstants;
import com.oga.sc.testpj.dto.TestDto;

import static org.assertj.core.api.Assertions.assertThat;

public class DelimitedFileConverterTest {
  private DelimitedFileConverter converter = new DelimitedFileConverter();

  // public static void main(String[] args) throws Exception {
  // DelimitedFileConverterTest test = new DelimitedFileConverterTest();
  // test.writeTest();
  // }

  @Test
  void writeTest() throws Exception {
    Path tempFile = Files.createTempFile("test", ".csv");
    System.out.println(System.getProperty("java.io.tmpdir"));
    TestDto dto1 = new TestDto("Taro", 20);
    TestDto dto2 = new TestDto("Satoshi", 30);
    List<TestDto> list = new ArrayList<>();
    list.add(dto1);
    list.add(dto2);

    converter.write(
        tempFile,
        FileConstants.SEPARATOR_CSV,
        FileConstants.DEFAULT_CHARSET,
        FileConstants.QUOTE_DOUBLE,
        list,
        TestDto.class);

    String content = Files.readString(tempFile);
    System.out.println("content = " + content);

    assertThat(content).contains("Taro");
    assertThat(content).contains("Satoshi");
  }
}
