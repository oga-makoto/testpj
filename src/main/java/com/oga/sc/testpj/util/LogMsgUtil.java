package com.oga.sc.testpj.util;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

// import lombok.RequiredArgsConstructor;

@Component
// @RequiredArgsConstructor
public class LogMsgUtil {
  // メッセージソース
  private final MessageSource msgSource;

  public LogMsgUtil(MessageSource msgSource) {
    this.msgSource = msgSource;
  }

  public String getMessage(String key, Object... params) {
    if (key == null) {
      throw new IllegalArgumentException("Message Key is null in LogMsgUtil format method");
    }

    Locale locale = LocaleContextHolder.getLocale();
    Object[] messageParams;
    if (params == null) {
      messageParams = new Object[] { key };
    } else {
      messageParams = new Object[params.length + 1];
      messageParams[0] = key;
      System.arraycopy(params, 0, messageParams, 1, params.length);
    }
    return msgSource.getMessage(key, messageParams, locale);
  }

}
