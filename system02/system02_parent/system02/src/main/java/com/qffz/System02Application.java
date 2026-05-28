package com.qffz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.server.servlet.context.ServletComponentScan;

@ServletComponentScan
@SpringBootApplication
public class System02Application {

	public static void main(String[] args) {
		SpringApplication.run(System02Application.class, args);
	}

}
