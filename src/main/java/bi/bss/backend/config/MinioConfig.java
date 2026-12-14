package bi.bss.backend.config;

import io.minio.MinioClient;
import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class MinioConfig {

    @Bean
    public MinioClient minioClient(MinioProperties proprietes) {
        exiger(proprietes.url(), "MINIO_URL");
        exiger(proprietes.accessKey(), "MINIO_ACCESS_KEY");
        exiger(proprietes.secretKey(), "MINIO_SECRET_KEY");
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        return MinioClient.builder()
                .endpoint(proprietes.url())
                .credentials(proprietes.accessKey(), proprietes.secretKey())
                .httpClient(httpClient)
                .build();
    }

    private static void exiger(String valeur, String nom) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalStateException(
                    "La variable " + nom + " (stockage objet Neon) est obligatoire");
        }
    }
}
