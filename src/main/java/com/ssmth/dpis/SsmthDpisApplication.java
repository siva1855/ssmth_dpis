package com.ssmth.dpis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.ssmth.dpis")
public class SsmthDpisApplication {

	private static final Logger logger = LoggerFactory.getLogger(SsmthDpisApplication.class);

	public static void main(String[] args) {
		logger.info("========SsmthDpisApplication class Started {}");
		SpringApplication.run(SsmthDpisApplication.class, args);
	}

	

}
