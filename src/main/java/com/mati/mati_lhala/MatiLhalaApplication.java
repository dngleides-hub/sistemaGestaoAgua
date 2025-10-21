package com.mati.mati_lhala;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.mati.mati_lhala")
public class MatiLhalaApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatiLhalaApplication.class, args);
	}

}
