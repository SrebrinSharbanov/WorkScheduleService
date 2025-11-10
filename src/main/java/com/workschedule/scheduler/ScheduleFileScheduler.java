package com.workschedule.scheduler;

import com.workschedule.service.ScheduleFileProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Slf4j
public class ScheduleFileScheduler {

	private final ScheduleFileProcessor scheduleFileProcessor;

	@Value("${schedule.files.incoming-path}")
	private String incomingPath;

	@Autowired
	public ScheduleFileScheduler(ScheduleFileProcessor scheduleFileProcessor) {
		this.scheduleFileProcessor = scheduleFileProcessor;
	}

	@Scheduled(cron = "0 * * * * ?") // Every minute
	public void checkForNewScheduleFiles() {
		log.debug("Checking for new schedule files in: {}", incomingPath);

		try {
			Path incomingDir = Paths.get(incomingPath);
			
			if (!Files.exists(incomingDir)) {
				log.error("Incoming directory does not exist: {}. Please create the required directory structure.", incomingPath);
				return;
			}

			if (!Files.isDirectory(incomingDir)) {
				log.error("Path is not a directory: {}", incomingPath);
				return;
			}

			File[] excelFiles = incomingDir.toFile().listFiles((dir, name) -> 
				name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls")
			);

			if (excelFiles == null || excelFiles.length == 0) {
				log.debug("No new Excel files found");
				return;
			}

			log.info("Found {} Excel file(s) to process", excelFiles.length);

			for (File file : excelFiles) {
				try {
					scheduleFileProcessor.processFile(file);
				} catch (Exception e) {
					log.error("Failed to process file: {}", file.getName(), e);
				}
			}

		} catch (Exception e) {
			log.error("Error checking for new schedule files", e);
		}
	}
}

