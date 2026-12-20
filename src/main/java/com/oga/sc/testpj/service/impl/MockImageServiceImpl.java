package com.oga.sc.testpj.service.impl;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.oga.sc.testpj.service.MockImageService;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class MockImageServiceImpl implements MockImageService {
  private static final Logger logger = LogManager.getLogger(MockImageServiceImpl.class);
  private final HttpClient httpClient;
  private final String mockApiUrl;
  private final S3Client s3Client;
  private final String bucket;
  private final String keyPrefix;
  private static final DateTimeFormatter FILE_NAME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

  public MockImageServiceImpl(
      @Value("${app.image.mock-api-url}") String mockApiUrl,
      S3Client s3Client,
      @Value("${spring.cloud.aws.s3.bucket}") String bucket,
      @Value("${app.image.key-prefix}") String keyPrefix) {
    this.httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    this.mockApiUrl = mockApiUrl;
    this.s3Client = s3Client;
    this.bucket = bucket;
    this.keyPrefix = keyPrefix;
  }

  @Override
  public String fetchAndSaveFixedImage(String queuePayload) {
    logger.info("Fetching fixed image from Mock-API: url={}, payload={}", mockApiUrl, queuePayload);

    byte[] pngBytes = fetchMockImageBytes(mockApiUrl);
    String key = buildObjectKey(keyPrefix);

    PutObjectRequest putRequest = PutObjectRequest.builder()
        .bucket(bucket)
        .key(key)
        .contentType("image/png")
        .build();

    s3Client.putObject(putRequest, RequestBody.fromBytes(pngBytes));
    logger.info("Saved PNG to S3: bucket={}, key={}, bytes={}", bucket, key, pngBytes.length);
    return key;
  }

  private byte[] fetchMockImageBytes(String url) {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(url))
        .timeout(Duration.ofSeconds(10))
        .GET()
        .build();

    try {
      HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
      int status = response.statusCode();
      if (status != 200) {
        throw new IllegalStateException("Mock-API returned HTTP status: " + status);
      }
      byte[] body = response.body();
      if (body == null || body.length == 0) {
        throw new IllegalStateException("Mock-API returned empty response body");
      }
      return body;
    } catch (IOException e) {
      throw new IllegalStateException("Failed to call Mock-API: " + url, e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while calling Mock-API: " + url, e);
    } catch (Exception e) {
      throw new IllegalStateException("Failed to call Mock-API Unexpected error: " + url, e);
    }
  }

  private String buildObjectKey(String prefix) {
    String normalizedPrefix = (prefix == null || prefix.isBlank())
        ? "image/"
        : (prefix.endsWith("/") ? prefix : prefix + "/");
    return normalizedPrefix + LocalDateTime.now().format(FILE_NAME_FORMAT) + ".png";
  }

}
