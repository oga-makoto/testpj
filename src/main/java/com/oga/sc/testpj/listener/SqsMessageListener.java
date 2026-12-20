package com.oga.sc.testpj.listener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import io.awspring.cloud.sqs.annotation.SqsListener;

@Component
public class SqsMessageListener {
  private static final Logger logger = LogManager.getLogger(SqsMessageListener.class);

  @SqsListener("${sqs.queue.test}")
  public void receive(String message) {
    logger.info(message);
  }
}
