package com.bank.debitcard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class DebitCardServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DebitCardServiceApplication.class, args);
	}
}
