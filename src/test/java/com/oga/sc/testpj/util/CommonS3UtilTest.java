package com.oga.sc.testpj.util;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@ExtendWith(MockitoExtension.class)
public class CommonS3UtilTest {
  @Mock
  S3Client s3Client;

  CommonS3Util s3Util;

  @BeforeEach
  void setUp() {
    s3Util = new CommonS3Util(s3Client, "test-bucket");
  }

  @Test
  void uploadFileCallsPutObject() {
    Path path = Path.of("dummy.txt");

    s3Util.uploadFile("key1", path);

    verify(s3Client).putObject(any(PutObjectRequest.class), eq(path));
  }
}
