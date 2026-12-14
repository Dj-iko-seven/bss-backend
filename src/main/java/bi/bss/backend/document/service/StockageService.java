package bi.bss.backend.document.service;

import bi.bss.backend.common.exception.RegleMetierException;
import bi.bss.backend.config.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Service
public class StockageService {

    private final MinioClient minioClient;
    private final MinioProperties proprietes;
    private volatile boolean bucketVerifie;

    public StockageService(MinioClient minioClient, MinioProperties proprietes) {
        this.minioClient = minioClient;
        this.proprietes = proprietes;
    }

    public void deposer(String cle, byte[] contenu, String typeMime) {
        assurerBucket();
        try (InputStream flux = new ByteArrayInputStream(contenu)) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket())
                    .object(cle)
                    .stream(flux, contenu.length, -1)
                    .contentType(typeMime == null ? "application/octet-stream" : typeMime)
                    .build());
        } catch (Exception ex) {
            throw new RegleMetierException("Echec du depot du fichier dans le stockage: " + ex.getMessage());
        }
    }

    public InputStream recuperer(String cle) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(bucket())
                    .object(cle)
                    .build());
        } catch (Exception ex) {
            throw new RegleMetierException("Fichier introuvable dans le stockage: " + ex.getMessage());
        }
    }

    public void supprimer(String cle) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucket())
                    .object(cle)
                    .build());
        } catch (Exception ex) {
            throw new RegleMetierException("Echec de la suppression du fichier: " + ex.getMessage());
        }
    }

    private void assurerBucket() {
        if (bucketVerifie) {
            return;
        }
        synchronized (this) {
            if (bucketVerifie) {
                return;
            }
            try {
                boolean existe = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket()).build());
                if (!existe) {
                    minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket()).build());
                }
                bucketVerifie = true;
            } catch (Exception ex) {
                throw new RegleMetierException("Stockage indisponible: " + ex.getMessage());
            }
        }
    }

    private String bucket() {
        return proprietes.bucket() == null || proprietes.bucket().isBlank()
                ? "bss-documents-prives" : proprietes.bucket();
    }
}
