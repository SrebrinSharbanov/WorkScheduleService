package com.workschedule.listener;

import com.workschedule.event.ScheduleFileProcessedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class FileArchiveListener {

	private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

	@Value("${schedule.files.archived-path}")
	private String archivedPath;

	@Value("${schedule.files.error-path}")
	private String errorPath;

	@EventListener
	public void handleScheduleFileProcessedEvent(ScheduleFileProcessedEvent event) {
		File file = event.getProcessedFile();
		
		if (event.isSuccess()) {
			archiveFile(file);
		} else {
			moveToError(file);
		}
	}

	private void archiveFile(File file) {
		try {
			Path archivedDir = Paths.get(archivedPath);
			if (!Files.exists(archivedDir)) {
				log.error("Archived directory does not exist: {}. Please create the required directory structure.", archivedPath);
				return;
			}

			if (!Files.isDirectory(archivedDir)) {
				log.error("Path is not a directory: {}", archivedPath);
				return;
			}

			String originalFileName = file.getName();
			String nameWithoutExtension = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
			String extension = originalFileName.substring(originalFileName.lastIndexOf('.'));
			
			LocalDateTime now = LocalDateTime.now();
			String timestamp = now.format(TIMESTAMP_FORMATTER);
			
			String newFileName = nameWithoutExtension + "_" + timestamp + extension;
			Path targetPath = archivedDir.resolve(newFileName);

			Files.move(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
			
			log.info("File archived successfully: {} -> {}", file.getName(), newFileName);
		} catch (IOException e) {
			log.error("Error archiving file: {}", file.getName(), e);
		}
	}

	private void moveToError(File file) {
		try {
			Path errorDir = Paths.get(errorPath);
			if (!Files.exists(errorDir)) {
				log.error("Error directory does not exist: {}. Please create the required directory structure.", errorPath);
				return;
			}

			if (!Files.isDirectory(errorDir)) {
				log.error("Path is not a directory: {}", errorPath);
				return;
			}

			String originalFileName = file.getName();
			String nameWithoutExtension = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
			String extension = originalFileName.substring(originalFileName.lastIndexOf('.'));
			
			LocalDateTime now = LocalDateTime.now();
			String timestamp = now.format(TIMESTAMP_FORMATTER);
			
			String newFileName = nameWithoutExtension + "_" + timestamp + extension;
			Path targetPath = errorDir.resolve(newFileName);

			Files.move(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
			
			log.info("File moved to error directory: {} -> {}", file.getName(), newFileName);
		} catch (IOException e) {
			log.error("Error moving file to error directory: {}", file.getName(), e);
		}
	}
}

