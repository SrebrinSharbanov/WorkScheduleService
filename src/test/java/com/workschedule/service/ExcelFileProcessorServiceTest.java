package com.workschedule.service;

import com.workschedule.exception.FileProcessingException;
import com.workschedule.model.WorkSchedule;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelFileProcessorServiceTest {

	private ExcelFileProcessorService excelFileProcessorService;

	@TempDir
	File tempDir;

	@BeforeEach
	void setUp() {
		excelFileProcessorService = new ExcelFileProcessorService();
	}

	@Test
	void testProcessExcelFileSuccess() throws IOException {
		File excelFile = createTestExcelFile("test-schedule.xlsx", true);

		List<WorkSchedule> schedules = excelFileProcessorService.processExcelFile(excelFile);

		assertNotNull(schedules);
		assertEquals(1, schedules.size());
		
		WorkSchedule schedule = schedules.get(0);
		assertNotNull(schedule.getDate());
		assertEquals(1, schedule.getShift());
		assertEquals("1001", schedule.getWorkCenter());
		assertEquals("40051012", schedule.getSalesOrder());
		assertEquals(10, schedule.getItem());
		assertEquals("1441225", schedule.getProductionOrder());
		assertEquals("80001234", schedule.getProduct());
		assertEquals(10000, schedule.getQuantity());
		assertEquals(480, schedule.getTimeInMinutes());
	}

	@Test
	void testProcessExcelFileWithEmptyRows() throws IOException {
		File excelFile = createTestExcelFileWithEmptyRows("test-empty.xlsx");

		List<WorkSchedule> schedules = excelFileProcessorService.processExcelFile(excelFile);

		assertNotNull(schedules);
		assertEquals(2, schedules.size());
		assertEquals("1441225", schedules.get(0).getProductionOrder());
		assertEquals("1441254", schedules.get(1).getProductionOrder());
	}

	@Test
	void testProcessExcelFileNotFound() {
		File nonExistentFile = new File(tempDir, "non-existent.xlsx");

		FileProcessingException exception = assertThrows(FileProcessingException.class, () -> {
			excelFileProcessorService.processExcelFile(nonExistentFile);
		});

		assertTrue(exception.getMessage().contains("Error reading Excel file"));
	}

	@Test
	void testProcessExcelFileInvalidDate() throws IOException {
		File excelFile = createTestExcelFileWithInvalidDate("test-invalid-date.xlsx");

		FileProcessingException exception = assertThrows(FileProcessingException.class, () -> {
			excelFileProcessorService.processExcelFile(excelFile);
		});

		assertTrue(exception.getMessage().contains("Error parsing row"));
	}

	private File createTestExcelFile(String filename, boolean includeHeader) throws IOException {
		File file = new File(tempDir, filename);
		try (FileOutputStream fos = new FileOutputStream(file);
			 Workbook workbook = new XSSFWorkbook()) {

			Sheet sheet = workbook.createSheet("Schedules");

			if (includeHeader) {
				Row headerRow = sheet.createRow(0);
				createCell(headerRow, 0, "Date");
				createCell(headerRow, 1, "Shift");
				createCell(headerRow, 2, "Work Center");
				createCell(headerRow, 3, "Sales Order");
				createCell(headerRow, 4, "Item");
				createCell(headerRow, 5, "Production Order");
				createCell(headerRow, 6, "Product");
				createCell(headerRow, 7, "Quantity");
				createCell(headerRow, 8, "Time (minutes)");
			}

			Row dataRow = sheet.createRow(includeHeader ? 1 : 0);
			createCell(dataRow, 0, "11.11.2025");
			createCell(dataRow, 1, 1);
			createCell(dataRow, 2, "1001");
			createCell(dataRow, 3, "40051012");
			createCell(dataRow, 4, 10);
			createCell(dataRow, 5, "1441225");
			createCell(dataRow, 6, "80001234");
			createCell(dataRow, 7, 10000);
			createCell(dataRow, 8, 480);

			workbook.write(fos);
		}
		return file;
	}

	private File createTestExcelFileWithEmptyRows(String filename) throws IOException {
		File file = new File(tempDir, filename);
		try (FileOutputStream fos = new FileOutputStream(file);
			 Workbook workbook = new XSSFWorkbook()) {

			Sheet sheet = workbook.createSheet("Schedules");

			Row headerRow = sheet.createRow(0);
			createCell(headerRow, 0, "Date");
			createCell(headerRow, 1, "Shift");
			createCell(headerRow, 2, "Work Center");
			createCell(headerRow, 3, "Sales Order");
			createCell(headerRow, 4, "Item");
			createCell(headerRow, 5, "Production Order");
			createCell(headerRow, 6, "Product");
			createCell(headerRow, 7, "Quantity");
			createCell(headerRow, 8, "Time (minutes)");

			Row dataRow = sheet.createRow(1);
			createCell(dataRow, 0, "11.11.2025");
			createCell(dataRow, 1, 1);
			createCell(dataRow, 2, "1001");
			createCell(dataRow, 3, "40051012");
			createCell(dataRow, 4, 10);
			createCell(dataRow, 5, "1441225");
			createCell(dataRow, 6, "80001234");
			createCell(dataRow, 7, 10000);
			createCell(dataRow, 8, 480);

			Row dataRow2 = sheet.createRow(3);
			createCell(dataRow2, 0, "12.11.2025");
			createCell(dataRow2, 1, 2);
			createCell(dataRow2, 2, "1002");
			createCell(dataRow2, 3, "40006523");
			createCell(dataRow2, 4, 20);
			createCell(dataRow2, 5, "1441254");
			createCell(dataRow2, 6, "80006547");
			createCell(dataRow2, 7, 20000);
			createCell(dataRow2, 8, 960);

			workbook.write(fos);
		}
		return file;
	}

	private File createTestExcelFileWithInvalidDate(String filename) throws IOException {
		File file = new File(tempDir, filename);
		try (FileOutputStream fos = new FileOutputStream(file);
			 Workbook workbook = new XSSFWorkbook()) {

			Sheet sheet = workbook.createSheet("Schedules");

			Row headerRow = sheet.createRow(0);
			createCell(headerRow, 0, "Date");

			Row dataRow = sheet.createRow(1);
			createCell(dataRow, 0, "invalid-date");

			workbook.write(fos);
		}
		return file;
	}

	private void createCell(Row row, int column, String value) {
		Cell cell = row.createCell(column);
		cell.setCellValue(value);
	}

	private void createCell(Row row, int column, int value) {
		Cell cell = row.createCell(column);
		cell.setCellValue(value);
	}
}

