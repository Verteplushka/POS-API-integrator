package edu.itmo.posintegrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan("edu.itmo.posintegrator.util")
public class PosintegratorApplication {

	public static void main(String[] args) {
		SpringApplication.run(PosintegratorApplication.class, args);
	}

}
