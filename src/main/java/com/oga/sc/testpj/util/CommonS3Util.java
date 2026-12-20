package com.oga.sc.testpj.util;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Object;

@Component
@Validated
public class CommonS3Util {

  private final S3Client s3Client;
  private final String bucketName;

  public CommonS3Util(
      S3Client s3Client,
      @Value("${spring.cloud.aws.s3.bucket}") String bucketName) {
    this.s3Client = s3Client;
    this.bucketName = bucketName;
  }

  public void uploadFile(@NotNull String objectKey, @NotNull Path uploadFilePath) {
    PutObjectRequest req = PutObjectRequest.builder()
        .bucket(bucketName)
        .key(objectKey).build();

    s3Client.putObject(req, uploadFilePath);
  }

  public void downloadFile(@NotNull String objectKey, @NotNull Path downloadFilePath) {
    GetObjectRequest req = GetObjectRequest.builder()
        .bucket(bucketName).key(objectKey).build();

    s3Client.getObject(req, downloadFilePath);
  }

  public boolean existObject(@NotNull String objectKey) {
    try {
      HeadObjectRequest req = HeadObjectRequest.builder()
          .bucket(bucketName).key(objectKey).build();
      s3Client.headObject(req);
      return true;
    } catch (NoSuchKeyException e) {
      return false;
    }
  }

  public void deleteFile(@NotNull String objectkey) {
    DeleteObjectRequest req = DeleteObjectRequest.builder()
        .bucket(bucketName).key(objectkey).build();

    s3Client.deleteObject(req);
  }

  public List<String> getListFilesByPrefix(String prefix) {
    List<String> keys = new ArrayList<>();
    String continuationToken = null;
    do {
      ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
          .bucket(bucketName)
          .prefix(prefix);

      if (continuationToken != null) {
        requestBuilder.continuationToken(continuationToken);
      }

      ListObjectsV2Response response = s3Client.listObjectsV2(requestBuilder.build());

      for (S3Object s3Object : response.contents()) {
        keys.add(s3Object.key());
      }

      continuationToken = Boolean.TRUE.equals(response.isTruncated())
          ? response.nextContinuationToken()
          : null;

    } while (continuationToken != null);

    return keys;
  }
}
