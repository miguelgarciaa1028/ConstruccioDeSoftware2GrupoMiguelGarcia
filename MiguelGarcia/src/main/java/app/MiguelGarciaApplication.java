package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "app")
@EnableConfigurationProperties
@EnableScheduling
public class MiguelGarciaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MiguelGarciaApplication.class, args);
    }
}