package com.oga.sc.testpj.common;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class FileConstants {
  private FileConstants() {
  }

  public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
  public static final String LINE_END_CRLF = "\r\n";
  public static final char SEPARATOR_CSV = ',';
  public static final char SEPARATOR_TSV = '\t';
  public static final char QUOTE_DOUBLE = '"';
  public static final char QUOTE_SINGLE = '\'';
  public static final char QUOTE_NONE = '\u0000';
}
