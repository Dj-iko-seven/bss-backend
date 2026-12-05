package bi.bss.backend.config;

import io.minio.MinioClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {

    @Bean
    public MinioClient minioClient(MinioProperties proprietes) {
        String accessKey = proprietes.accessKey() == null || proprietes.accessKey().isBlank()
                ? "minioadmin" : proprietes.accessKey();
        String secretKey = proprietes.secretKey() == null || proprietes.secretKey().isBlank()
                ? "minioadmin" : proprietes.secretKey();
        return MinioClient.builder()
                .endpoint(proprietes.url())
                .credentials(accessKey, secretKey)
                .build();
    }
}
