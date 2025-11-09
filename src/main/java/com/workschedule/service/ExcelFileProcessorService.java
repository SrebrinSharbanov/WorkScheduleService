package com.workschedule.service;

import com.workschedule.exception.FileProcessingException;
import com.workschedule.model.WorkSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ExcelFileProcessorService {

	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

	public List<WorkSchedule> processExcelFile(File file) {
		log.info("Processing Excel file: {}", file.getName());

		List<WorkSchedule> workSchedules = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(file);
			 Workbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			log.debug("Excel sheet has {} rows", sheet.getLastRowNum() + 1);

			// Skip header row (row 0), start from row 1
			for (int i = 1; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				if (row == null) {
					continue;
				}

				try {
					WorkSchedule schedule = parseRow(row);
					workSchedules.add(schedule);
				} catch (Exception e) {
					log.error("Error parsing row {}: {}", i + 1, e.getMessage(), e);
					throw new FileProcessingException("Error parsing row " + (i + 1) + ": " + e.getMessage(), e);
				}
			}

			log.info("Successfully processed {} schedules from file: {}", workSchedules.size(), file.getName());
		} catch (IOException e) {
			log.error("Error reading Excel file: {}", file.getName(), e);
			throw new FileProcessingException("Error reading Excel file: " + file.getName(), e);
		}

		return workSchedules;
	}

	private WorkSchedule parseRow(Row row) throws FileProcessingException {
		// Read all cell values into array
		Object[] values = new Object[9];
		for (int col = 0; col < 9; col++) {
			Cell cell = row.getCell(col);
			values[col] = getCellValue(cell);
		}

		WorkSchedule schedule = new WorkSchedule();

		schedule.setDate(parseDate(values[0]));
		schedule.setShift((Integer) values[1]);
		schedule.setWorkCenter(String.valueOf(values[2]).trim());
		
		if (values[3] != null) {
			schedule.setSalesOrder(String.valueOf(values[3]).trim());
		}
		
		if (values[4] != null) {
			schedule.setItem((Integer) values[4]);
		}
		
		schedule.setProductionOrder(String.valueOf(values[5]).trim());
		
		if (values[6] != null) {
			schedule.setProduct(String.valueOf(values[6]).trim());
		}
		
		schedule.setQuantity((Integer) values[7]);
		
		if (values[8] != null) {
			schedule.setTimeInMinutes((Integer) values[8]);
		}

		return schedule;
	}

	private Object getCellValue(Cell cell) {
		if (cell == null) {
			return null;
		}
		if (cell.getCellType() == CellType.NUMERIC) {
			return (int) cell.getNumericCellValue();
		} else if (cell.getCellType() == CellType.STRING) {
			return cell.getStringCellValue();
		}
		return null;
	}

	private LocalDate parseDate(Object value) throws FileProcessingException {
		try {
			return LocalDate.parse(String.valueOf(value).trim(), DATE_FORMATTER);
		} catch (Exception e) {
			throw new FileProcessingException("Invalid date format. Expected format: dd.MM.yyyy");
		}
	}
}
