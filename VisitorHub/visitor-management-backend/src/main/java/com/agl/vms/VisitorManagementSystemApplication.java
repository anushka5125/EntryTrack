package com.agl.vms;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VisitorManagementSystemApplication {
	Logger logger = LoggerFactory.getLogger(VisitorManagementSystemApplication.class);
	public static void main(String[] args) {
		SpringApplication.run(VisitorManagementSystemApplication.class, args);
	}
	@PostConstruct
	public void init() {
		logger.error("Visitor Application started successfully");
		logger.info("Visitor Application started successfully");
	}
}
