package com.hrrms.resume.config;

import cn.hutool.core.util.StrUtil;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

/**
 * Cloudflare R2 S3-compatible client.
 */
@Configuration
@RequiredArgsConstructor
public class R2ClientConfig {

    private final R2StorageConfig r2StorageConfig;

    @Bean
    @ConditionalOnExpression("'${file.storage.type:r2}'.equalsIgnoreCase('r2')")
    public S3Client r2S3Client() {
        validateR2Config();

        return S3Client.builder()
                .endpointOverride(URI.create(r2StorageConfig.getEndpoint()))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(
                                r2StorageConfig.getAccessKeyId(),
                                r2StorageConfig.getSecretAccessKey()
                        )
                ))
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true)
                        .chunkedEncodingEnabled(false)
                        .build())
                .build();
    }

    private void validateR2Config() {
        if (StrUtil.hasBlank(
                r2StorageConfig.getAccountId(),
                r2StorageConfig.getAccessKeyId(),
                r2StorageConfig.getSecretAccessKey(),
                r2StorageConfig.getBucket()
        )) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(),
                    "R2配置不完整，请设置R2_ACCOUNT_ID、R2_ACCESS_KEY_ID、R2_SECRET_ACCESS_KEY");
        }
    }
}
