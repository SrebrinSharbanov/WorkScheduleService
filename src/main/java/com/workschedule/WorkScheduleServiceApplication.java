package com.workschedule;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Slf4j
public class WorkScheduleServiceApplication {

	public static void main(String[] args) {
		log.info("Starting WorkScheduleService application...");
		SpringApplication.run(WorkScheduleServiceApplication.class, args);
		log.info("WorkScheduleService application started successfully!");
	}
}

