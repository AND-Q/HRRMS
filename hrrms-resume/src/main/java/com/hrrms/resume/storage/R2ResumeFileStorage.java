package com.hrrms.resume.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.config.R2StorageConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class R2ResumeFileStorage {

    private static final String R2_SCHEME = "r2://";
    private static final DateTimeFormatter DATE_PATH_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/");

    private final R2StorageConfig r2StorageConfig;
    private final ObjectProvider<S3Client> s3ClientProvider;

    public StoredFile store(MultipartFile file) throws IOException {
        S3Client s3Client = getS3Client();
        String key = buildObjectKey(file.getOriginalFilename());

        PutObjectRequest.Builder requestBuilder = PutObjectRequest.builder()
                .bucket(r2StorageConfig.getBucket())
                .key(key)
                .contentLength(file.getSize());

        if (StrUtil.isNotBlank(file.getContentType())) {
            requestBuilder.contentType(file.getContentType());
        }

        try {
            s3Client.putObject(requestBuilder.build(),
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (SdkException e) {
            throw new IOException("上传文件到R2失败", e);
        }

        return new StoredFile(toLocation(key));
    }

    public byte[] read(String location) throws IOException {
        S3Client s3Client = getS3Client();
        R2ObjectLocation objectLocation = extractObjectLocation(location);

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(objectLocation.bucket())
                .key(objectLocation.key())
                .build();

        try (ResponseInputStream<GetObjectResponse> inputStream = s3Client.getObject(request)) {
            return inputStream.readAllBytes();
        } catch (SdkException e) {
            throw new IOException("从R2读取文件失败", e);
        }
    }

    public StoredFileResource openAsFile(String location, String originalFilename) throws IOException {
        String suffix = buildTempFileSuffix(originalFilename);
        File tempFile = Files.createTempFile("hrrms-resume-", suffix).toFile();
        try {
            Files.write(tempFile.toPath(), read(location));
            return new StoredFileResource(tempFile, true);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(tempFile.toPath());
            throw e;
        }
    }

    public void delete(String location) throws IOException {
        S3Client s3Client = getS3Client();
        R2ObjectLocation objectLocation = extractObjectLocation(location);

        DeleteObjectRequest request = DeleteObjectRequest.builder()
                .bucket(objectLocation.bucket())
                .key(objectLocation.key())
                .build();
        try {
            s3Client.deleteObject(request);
        } catch (SdkException e) {
            throw new IOException("删除R2文件失败", e);
        }
    }

    public boolean isR2Location(String location) {
        return location != null && location.startsWith(R2_SCHEME);
    }

    private String buildObjectKey(String originalFilename) {
        String extension = FileUtil.extName(originalFilename);
        String prefix = normalizePrefix(r2StorageConfig.getPrefix());
        return prefix + LocalDate.now().format(DATE_PATH_FORMATTER)
                + IdUtil.simpleUUID() + "." + extension;
    }

    private String normalizePrefix(String prefix) {
        if (StrUtil.isBlank(prefix)) {
            return "";
        }
        return prefix.endsWith("/") ? prefix : prefix + "/";
    }

    private String toLocation(String key) {
        return R2_SCHEME + r2StorageConfig.getBucket() + "/" + key;
    }

    private R2ObjectLocation extractObjectLocation(String location) {
        URI uri = URI.create(location);
        String key = uri.getPath();
        if (key == null || key.length() <= 1) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        String bucket = StrUtil.blankToDefault(uri.getHost(), r2StorageConfig.getBucket());
        return new R2ObjectLocation(bucket, key.substring(1));
    }

    private String buildTempFileSuffix(String originalFilename) {
        String extension = FileUtil.extName(originalFilename);
        if (StrUtil.isBlank(extension)) {
            return ".tmp";
        }
        return "." + extension;
    }

    private S3Client getS3Client() {
        S3Client s3Client = s3ClientProvider.getIfAvailable();
        if (s3Client == null) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(), "R2存储未启用");
        }
        return s3Client;
    }

    private record R2ObjectLocation(String bucket, String key) {
    }
}
