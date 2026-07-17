package com.uasz.reactifs_management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReactifsManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReactifsManagementApplication.class, args);
	}

}
