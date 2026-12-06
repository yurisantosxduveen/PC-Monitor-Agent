package com.pcmonitor.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PcMonitorAgentApplication {

	public static void main(String[] args) {
		SpringApplication.run(PcMonitorAgentApplication.class, args);

	}

}
