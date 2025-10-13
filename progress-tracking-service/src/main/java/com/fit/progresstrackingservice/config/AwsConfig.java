package com.fit.progresstrackingservice.config;


import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AwsConfig {
//    private final Dotenv dotenv=Dotenv.configure().directory("C:\\HOCTAP\\KLTN\\BE-KLTN\\iuh_e-learning_english_be\\progress-tracking-service").load();
////    private final Dotenv dotenv = Dotenv.load();
//
//    private final String accessKey=dotenv.get("AWS_ACCESS_KEY");
//    private final String secretKey=dotenv.get("AWS_SECRET_KEY");
//    private final String region=dotenv.get("AWS_REGION");

    private final Dotenv dotenv = Dotenv.configure()
            .directory(System.getProperty("user.dir")+"/progress-tracking-service")
            .ignoreIfMissing()
            .load();

    private final String accessKey = dotenv.get("AWS_ACCESS_KEY");
    private final String secretKey = dotenv.get("AWS_SECRET_KEY");
    private final String region   = dotenv.get("AWS_REGION");
//    private final String region ="ap-southeast-1";
    private final String bucket   = dotenv.get("AWS_S3_BUCKET_NAME");

    @Bean
    public DynamoDbClient dynamoDbClient(){
        return DynamoDbClient.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .build();
    }
    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient){
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }
    @Bean
    public S3Client s3Client(){
        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey,secretKey)))
                .build();
    }
}
