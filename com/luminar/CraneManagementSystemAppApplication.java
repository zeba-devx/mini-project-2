package com.luminar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CraneManagementSystemAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(CraneManagementSystemAppApplication.class, args);
	}

}
