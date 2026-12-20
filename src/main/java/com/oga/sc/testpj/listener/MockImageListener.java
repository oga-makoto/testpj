package com.oga.sc.testpj.listener;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.oga.sc.testpj.service.MockImageService;

@Component
public class MockImageListener {
  // ロガー
  private static final Logger logger = LogManager.getLogger(MockImageListener.class);
  private final MockImageService mockImageService;

  public MockImageListener(MockImageService mockImageService) {
    this.mockImageService = mockImageService;
  }

  @JmsListener(destination = "${app.image.queue-name}")
  public void receiveMessage(String message) {
    logger.info("Received message from image.queue: {}", message);
    mockImageService.fetchAndSaveFixedImage(message);
  }
}
