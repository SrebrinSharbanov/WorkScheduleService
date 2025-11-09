package com.workschedule.service;

import com.workschedule.event.ScheduleFileProcessedEvent;
import com.workschedule.exception.FileProcessingException;
import com.workschedule.model.WorkSchedule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
@Slf4j
public class ScheduleFileProcessor {

	private final ExcelFileProcessorService excelFileProcessorService;
	private final WorkScheduleService workScheduleService;
	private final ApplicationEventPublisher eventPublisher;

	@Value("${schedule.files.incoming-path}")
	private String incomingPath;

	@Value("${schedule.files.processing-path}")
	private String processingPath;

	@Autowired
	public ScheduleFileProcessor(ExcelFileProcessorService excelFileProcessorService,
								WorkScheduleService workScheduleService,
								ApplicationEventPublisher eventPublisher) {
		this.excelFileProcessorService = excelFileProcessorService;
		this.workScheduleService = workScheduleService;
		this.eventPublisher = eventPublisher;
	}

	public void processFile(File file) {
		log.info("Starting to process file: {}", file.getName());

		File processingFile = null;
		try {
			// 1. Move file to processing directory
			processingFile = moveToProcessing(file);
			log.debug("File moved to processing: {}", processingFile.getAbsolutePath());

			// 2. Parse Excel file
			List<WorkSchedule> schedules = excelFileProcessorService.processExcelFile(processingFile);
			log.debug("Parsed {} schedules from file", schedules.size());

			// 3. Save/Update schedules (upsert logic)
			for (WorkSchedule schedule : schedules) {
				workScheduleService.saveOrUpdateWorkSchedule(schedule);
			}

			log.info("Successfully processed file: {} - {} records saved/updated", 
					processingFile.getName(), schedules.size());

			// 4. Publish event for successful processing
			eventPublisher.publishEvent(
				new ScheduleFileProcessedEvent(this, processingFile, schedules.size(), true)
			);

		} catch (Exception e) {
			log.error("Error processing file: {}", file.getName(), e);
			
			// Publish event for failed processing
			File errorFile = processingFile != null ? processingFile : file;
			eventPublisher.publishEvent(
				new ScheduleFileProcessedEvent(this, errorFile, 0, false)
			);
			
			throw new FileProcessingException("Failed to process file: " + file.getName(), e);
		}
	}

	private File moveToProcessing(File file) throws IOException {
		Path processingDir = Paths.get(processingPath);
		if (!Files.exists(processingDir)) {
			log.error("Processing directory does not exist: {}. Please create the required directory structure.", processingPath);
			throw new IOException("Processing directory does not exist: " + processingPath);
		}

		if (!Files.isDirectory(processingDir)) {
			log.error("Path is not a directory: {}", processingPath);
			throw new IOException("Path is not a directory: " + processingPath);
		}

		Path sourcePath = file.toPath();
		Path targetPath = processingDir.resolve(file.getName());

		Files.move(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
		
		return targetPath.toFile();
	}
}

