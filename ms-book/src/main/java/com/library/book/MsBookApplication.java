package com.library.book;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.library.book", "http", "exceptions"})
public class MsBookApplication {

	private static final Logger LOGGER = LoggerFactory.getLogger(MsBookApplication.class);

	public static void main(String[] args) {
		ConfigurableApplicationContext ctx = SpringApplication.run(MsBookApplication.class, args);

		String mongoDbHost = ctx.getEnvironment().getProperty("spring.data.mongodb.host");
		String mongoDbPort = ctx.getEnvironment().getProperty("spring.data.mongodb.port");
		String mongoDbDatabase = ctx.getEnvironment().getProperty("spring.data.mongodb.database");

		LOGGER.info("Conectado a MongoDB: {}:{}/{}", mongoDbHost, mongoDbPort, mongoDbDatabase);
	}
}

