package bi.bss.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bss.stockage.minio")
public record MinioProperties(String url, String accessKey, String secretKey, String bucket) {
}
