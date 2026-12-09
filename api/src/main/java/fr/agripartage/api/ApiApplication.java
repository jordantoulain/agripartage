package fr.agripartage.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * Point d'entrée de l'API AgriPartage (CUMA du Haut-Limousin).
 */
@SpringBootApplication
@EntityScan("fr.agripartage.api")
public class ApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiApplication.class, args);
	}

}
