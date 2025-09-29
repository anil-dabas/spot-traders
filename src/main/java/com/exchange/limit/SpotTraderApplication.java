package com.exchange.limit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@Slf4j
@SpringBootApplication
@EnableConfigurationProperties
public class SpotTraderApplication {

	public static void main(String[] args) {
		log.info("Starting Spot Trader Application...");
		SpringApplication.run(SpotTraderApplication.class, args);
		log.info("Spot Trader Application started successfully");
	}

}
