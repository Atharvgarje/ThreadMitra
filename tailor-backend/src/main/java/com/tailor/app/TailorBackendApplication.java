package com.tailor.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TailorBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(TailorBackendApplication.class, args);
	}

}
