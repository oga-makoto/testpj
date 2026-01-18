package com.oga.score.testpj.listener;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.oga.score.testpj.common.MsgId;
import com.oga.score.testpj.service.ScoreService;
import com.oga.score.testpj.util.LogMsgUtil;
import com.oga.score.testpj.xmlmodel.ScoreXml;

@Component
public class ScoreListener {
  // ロガー
  private static final Logger logger = LogManager.getLogger(ScoreListener.class);
  private final LogMsgUtil logutil;

  private final ScoreService scoreService;

  public ScoreListener(LogMsgUtil logutil, ScoreService scoreService) {
    this.logutil = logutil;
    this.scoreService = scoreService;
  }

  @JmsListener(destination = "test.queue")
  public void receiveMessage(String xmlMsg) {
    logger.info(logutil.getMessage(MsgId.MQ_RECEIVED, xmlMsg));

    try {
      List<ScoreXml> scores = scoreService.processScoresXml(xmlMsg);
      scoreService.putChangedTsvToS3(scores);
      scoreService.upsertScores(scores);
    } catch (Exception e) {
      logger.error(e.getMessage());
    }
  }
}
