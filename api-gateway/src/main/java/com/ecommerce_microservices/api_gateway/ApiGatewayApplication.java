package com.ecommerce_microservices.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.logging.Level;
import java.util.logging.Logger;

@SpringBootApplication
public class ApiGatewayApplication {

	public static void main(String[] args) {
		Logger logger = Logger.getLogger(ApiGatewayApplication.class.getName());
		SpringApplication.run(ApiGatewayApplication.class, args);
		logger.log(Level.INFO, "API Gateway Started");
	}

}
