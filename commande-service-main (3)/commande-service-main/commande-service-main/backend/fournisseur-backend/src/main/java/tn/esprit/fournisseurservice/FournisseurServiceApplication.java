package tn.esprit.fournisseurservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {
        "tn.esprit.fournisseurservice.entity",
        "com.example.entrepriseservice.entity"
})
@EnableJpaRepositories(basePackages = {
        "tn.esprit.fournisseurservice.repository",
        "com.example.entrepriseservice.repository"
})
public class FournisseurServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FournisseurServiceApplication.class, args);
    }
}
