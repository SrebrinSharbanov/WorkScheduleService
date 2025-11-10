package com.workschedule.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@Slf4j
public class FileCleanupScheduler {

	@Value("${schedule.files.archived-path}")
	private String archivedPath;

	@Value("${schedule.files.error-path:work-schedules/error}")
	private String errorPath;

	@Value("${schedule.files.cleanup.days-to-keep:90}")
	private int daysToKeep;

	@Scheduled(fixedDelay = 86400000) // Every 24 hours
	public void cleanupOldFiles() {
		log.info("Starting cleanup of old archived and error files (older than {} days)", daysToKeep);

		try {
			cleanupDirectory(archivedPath);
			cleanupDirectory(errorPath);

			log.info("File cleanup completed successfully");
		} catch (Exception e) {
			log.error("Error during file cleanup", e);
		}
	}

	private void cleanupDirectory(String directoryPath) {
		try {
			Path dir = Paths.get(directoryPath);
			
			if (!Files.exists(dir) || !Files.isDirectory(dir)) {
				log.debug("Directory does not exist or is not a directory: {}", directoryPath);
				return;
			}

			File[] files = dir.toFile().listFiles(File::isFile);
			if (files == null || files.length == 0) {
				log.debug("No files to clean up in directory: {}", directoryPath);
				return;
			}

			LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
			int deletedCount = 0;

			for (File file : files) {
				LocalDateTime fileModifiedTime = LocalDateTime.ofInstant(
						Instant.ofEpochMilli(file.lastModified()),
						ZoneId.systemDefault()
				);

				if (fileModifiedTime.isBefore(cutoffDate)) {
					try {
						Files.delete(file.toPath());
						deletedCount++;
						log.debug("Deleted old file: {} (last modified: {})", file.getName(), fileModifiedTime);
					} catch (Exception e) {
						log.warn("Failed to delete file: {}", file.getName(), e);
					}
				}
			}

			if (deletedCount > 0) {
				log.info("Cleaned up {} old file(s) from directory: {}", deletedCount, directoryPath);
			} else {
				log.debug("No old files to clean up in directory: {}", directoryPath);
			}

		} catch (Exception e) {
			log.error("Error cleaning up directory: {}", directoryPath, e);
		}
	}
}

