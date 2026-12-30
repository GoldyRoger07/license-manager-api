package com.raikiservices.licensemanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync      // Permet d'envoyer les emails en arrière-plan
@EnableScheduling // Prêt pour vos futures tâches planifiées (alertes d'expiration)
public class LicensemanagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(LicensemanagerApplication.class, args);
	}

}
