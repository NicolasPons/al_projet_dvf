//By Léo Piton M1 AL
package fr.esgi.dvf.adapter.out.stockage;

import fr.esgi.dvf.application.port.out.StockagePdfPort;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

@Component
public class StockageS3 implements StockagePdfPort {

    private final MinioClient client;
    private final String bucket;
    private volatile boolean bucketPret = false;

    public StockageS3(@Value("${stockage.endpoint}") String endpoint,
                      @Value("${stockage.access-key}") String accessKey,
                      @Value("${stockage.secret-key}") String secretKey,
                      @Value("${stockage.bucket}") String bucket) {
        this.client = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        this.bucket = bucket;
    }

    @Override
    public void enregistrer(String nomFichier, byte[] contenu) {
        try {
            creerBucketSiAbsent();
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(nomFichier)
                    .stream(new ByteArrayInputStream(contenu), contenu.length, -1)
                    .contentType("application/pdf")
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Échec de l'envoi du PDF vers le stockage S3", e);
        }
    }

    @Override
    public byte[] lire(String nomFichier) {
        try (InputStream in = client.getObject(GetObjectArgs.builder()
                .bucket(bucket).object(nomFichier).build())) {
            return in.readAllBytes();
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de lire " + nomFichier + " depuis le stockage S3", e);
        }
    }

    private void creerBucketSiAbsent() throws Exception {
        if (bucketPret) return;
        if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
        bucketPret = true;
    }
}