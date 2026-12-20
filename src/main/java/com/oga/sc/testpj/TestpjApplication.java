package com.oga.sc.testpj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import io.awspring.cloud.sqs.config.SqsBootstrapConfiguration;

@SpringBootApplication
@Import(SqsBootstrapConfiguration.class)
public class TestpjApplication {

	public static void main(String[] args) {
		SpringApplication.run(TestpjApplication.class, args);
	}

}
