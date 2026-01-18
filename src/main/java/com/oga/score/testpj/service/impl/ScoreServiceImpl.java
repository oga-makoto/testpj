package com.oga.score.testpj.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oga.score.testpj.entity.Score;
import com.oga.score.testpj.mapper.ScoreMapper;
import com.oga.score.testpj.service.ScoreService;
import com.oga.score.testpj.util.XmlParser;
import com.oga.score.testpj.xmlmodel.ScoreXml;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class ScoreServiceImpl implements ScoreService {
  private static final Logger logger = LogManager.getLogger(ScoreServiceImpl.class);
  private final Validator validator;
  private final S3Client s3Client;
  private final String bucket;
  private final ScoreMapper scoreMapper;

  public ScoreServiceImpl(
      ScoreMapper scoreMapper,
      S3Client s3Client,
      @Value("${cloud.aws.s3.bucket}") String bucket) {
    ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    this.validator = factory.getValidator();
    this.scoreMapper = scoreMapper;
    this.s3Client = s3Client;
    this.bucket = bucket;
  }

  @Override
  public List<ScoreXml> processScoresXml(String xml) {
    List<ScoreXml> checkedScoeres = new ArrayList<ScoreXml>();
    try {
      List<ScoreXml> scoeres = XmlParser.parseScoreXmlList(xml);
      checkedScoeres = validateScores(scoeres);
    } catch (Exception e) {
      logger.error(e.getMessage());
    }
    return checkedScoeres;
  }

  private List<ScoreXml> validateScores(List<ScoreXml> scoeres) {
    List<ScoreXml> results = new ArrayList<ScoreXml>();
    for (ScoreXml score : scoeres) {
      Set<ConstraintViolation<ScoreXml>> violations = validator.validate(score);
      if (violations.isEmpty()) {
        results.add(score);
      }
      if (!violations.isEmpty()) {
        for (ConstraintViolation<ScoreXml> v : violations) {
          logger.error("Validation error : {} - {}", v.getPropertyPath(), v.getMessage());
        }
      }
    }

    return results;
  }

  @Override
  public void putChangedTsvToS3(List<ScoreXml> scores) {
    byte[] scoreTsv = createTsv(scores);
    putToS3(scoreTsv);
  }

  private byte[] createTsv(List<ScoreXml> scores) {
    try (
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, StandardCharsets.UTF_8);
        CSVPrinter printer = new CSVPrinter(
            writer,
            CSVFormat.TDF.builder()
                .setHeader("id", "名前", "点数")
                .get())) {
      for (ScoreXml score : scores) {
        printer.printRecord(
            score.getId(),
            score.getName(),
            score.getScore());
      }
      printer.flush();
      return baos.toByteArray();

    } catch (Exception e) {
      logger.error(e.getMessage());
    }
    return null;
  }

  private void putToS3(byte[] scoreTsv) {
    String key = String.format(
        "score/%s.tsv",
        LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

    PutObjectRequest request = PutObjectRequest.builder()
        .bucket(bucket)
        .key(key)
        .contentType("text/tab-separated-values")
        .build();

    s3Client.putObject(request, RequestBody.fromBytes(scoreTsv));
    logger.info("TSV uploaded to S3. key={}", key);
  }

  @Override
  @Transactional
  public int upsertScores(List<ScoreXml> scores) {
    int affected = 0;

    for (ScoreXml xml : scores) {
      Score entity = toEntity(xml);
      affected += scoreMapper.upsert(entity);
    }

    logger.info("Upsert finished. affectedRows={}", affected);
    return affected;
  }

  private Score toEntity(ScoreXml xml) {
    Score score = new Score();
    score.setId(xml.getId());
    score.setName(xml.getName());
    score.setScore(xml.getScore());
    return score;
  }

}
