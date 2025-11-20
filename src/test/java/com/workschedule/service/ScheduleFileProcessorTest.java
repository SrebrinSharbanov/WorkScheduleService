package com.workschedule.service;

import com.workschedule.event.ScheduleFileProcessedEvent;
import com.workschedule.exception.FileProcessingException;
import com.workschedule.model.WorkSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleFileProcessorTest {

	@Mock
	private ExcelFileProcessorService excelFileProcessorService;

	@Mock
	private WorkScheduleService workScheduleService;

	@Mock
	private ApplicationEventPublisher eventPublisher;

	@InjectMocks
	private ScheduleFileProcessor scheduleFileProcessor;

	private Path tempDir;
	private File testFile;

	@BeforeEach
	void setUp() throws IOException {
		tempDir = Files.createTempDirectory("test-processing");
		ReflectionTestUtils.setField(scheduleFileProcessor, "processingPath", tempDir.toString());
		
		testFile = File.createTempFile("test-schedule", ".xlsx", tempDir.toFile());
	}

	@Test
	void testProcessFileSuccess() throws IOException {
		WorkSchedule testSchedule = createTestSchedule();
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(excelFileProcessorService.processExcelFile(any(File.class))).thenReturn(schedules);
		when(workScheduleService.saveOrUpdateWorkSchedule(any(WorkSchedule.class))).thenReturn(testSchedule);

		scheduleFileProcessor.processFile(testFile);

		verify(excelFileProcessorService, times(1)).processExcelFile(any(File.class));
		verify(workScheduleService, times(1)).saveOrUpdateWorkSchedule(any(WorkSchedule.class));
		
		ArgumentCaptor<ScheduleFileProcessedEvent> eventCaptor = ArgumentCaptor.forClass(ScheduleFileProcessedEvent.class);
		verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
		
		ScheduleFileProcessedEvent event = eventCaptor.getValue();
		assertTrue(event.isSuccess());
		assertEquals(1, event.getRecordsProcessed());
	}

	@Test
	void testProcessFileExcelProcessingError() {
		when(excelFileProcessorService.processExcelFile(any(File.class)))
				.thenThrow(new FileProcessingException("Excel processing error"));

		FileProcessingException exception = assertThrows(FileProcessingException.class, () -> {
			scheduleFileProcessor.processFile(testFile);
		});

		assertTrue(exception.getMessage().contains("Failed to process file"));
		verify(excelFileProcessorService, times(1)).processExcelFile(any(File.class));
		verify(workScheduleService, never()).saveOrUpdateWorkSchedule(any(WorkSchedule.class));
		
		ArgumentCaptor<ScheduleFileProcessedEvent> eventCaptor = ArgumentCaptor.forClass(ScheduleFileProcessedEvent.class);
		verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
		
		ScheduleFileProcessedEvent event = eventCaptor.getValue();
		assertFalse(event.isSuccess());
		assertEquals(0, event.getRecordsProcessed());
	}

	@Test
	void testProcessFileSaveError() {
		WorkSchedule testSchedule = createTestSchedule();
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(excelFileProcessorService.processExcelFile(any(File.class))).thenReturn(schedules);
		when(workScheduleService.saveOrUpdateWorkSchedule(any(WorkSchedule.class)))
				.thenThrow(new RuntimeException("Save error"));

		FileProcessingException exception = assertThrows(FileProcessingException.class, () -> {
			scheduleFileProcessor.processFile(testFile);
		});

		assertTrue(exception.getMessage().contains("Failed to process file"));
		verify(excelFileProcessorService, times(1)).processExcelFile(any(File.class));
		verify(workScheduleService, times(1)).saveOrUpdateWorkSchedule(any(WorkSchedule.class));
		
		ArgumentCaptor<ScheduleFileProcessedEvent> eventCaptor = ArgumentCaptor.forClass(ScheduleFileProcessedEvent.class);
		verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
		
		ScheduleFileProcessedEvent event = eventCaptor.getValue();
		assertFalse(event.isSuccess());
	}

	private WorkSchedule createTestSchedule() {
		WorkSchedule schedule = new WorkSchedule();
		schedule.setDate(LocalDate.now());
		schedule.setShift(1);
		schedule.setWorkCenter("1001");
		schedule.setSalesOrder("40051012");
		schedule.setItem(10);
		schedule.setProductionOrder("1441225");
		schedule.setProduct("80001234");
		schedule.setQuantity(10000);
		return schedule;
	}
}

