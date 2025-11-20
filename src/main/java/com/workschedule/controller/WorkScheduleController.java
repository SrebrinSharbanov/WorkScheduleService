package com.workschedule.controller;

import com.workschedule.dto.WorkScheduleDTO;
import com.workschedule.model.WorkSchedule;
import com.workschedule.service.WorkScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedules")
@Slf4j
public class WorkScheduleController {

	private final WorkScheduleService workScheduleService;

	@Autowired
	public WorkScheduleController(WorkScheduleService workScheduleService) {
		this.workScheduleService = workScheduleService;
	}

	@GetMapping
	public ResponseEntity<List<WorkScheduleDTO>> getSchedules(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam(required = false) Integer shift,
			@RequestParam(required = false) String workCenter) {
		
		log.info("GET /api/schedules - date: {}, shift: {}, workCenter: {}", date, shift, workCenter);

		List<WorkSchedule> schedules;

		if (date != null && shift != null) {
			schedules = workScheduleService.findByDateAndShift(date, shift);
		} else if (date != null && workCenter != null) {
			schedules = workScheduleService.findByDateAndWorkCenter(date, workCenter);
		} else if (date != null) {
			schedules = workScheduleService.findByDate(date);
		} else if (workCenter != null) {
			schedules = workScheduleService.findByWorkCenter(workCenter);
		} else {
			schedules = workScheduleService.findAll();
		}

		List<WorkScheduleDTO> dtoList = schedules.stream()
				.map(this::convertToDTO)
				.collect(Collectors.toList());

		log.debug("Returning {} schedules", dtoList.size());
		return ResponseEntity.ok(dtoList);
	}

	@GetMapping("/{id}")
	public ResponseEntity<WorkScheduleDTO> getScheduleById(@PathVariable UUID id) {
		log.info("GET /api/schedules/{}", id);
		
		return workScheduleService.findById(id)
				.map(this::convertToDTO)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}
	
	@PostMapping
	public ResponseEntity<WorkScheduleDTO> createSchedule(@RequestBody WorkScheduleDTO dto) {
		log.info("POST /api/schedules - Creating new schedule");
		
		WorkSchedule workSchedule = convertToEntity(dto);
		WorkSchedule created = workScheduleService.createSchedule(workSchedule);

		log.info("Schedule created successfully with ID: {}", created.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(created));
	}

	@PutMapping("/{id}")
	public ResponseEntity<WorkScheduleDTO> updateSchedule(@PathVariable UUID id, @RequestBody WorkScheduleDTO dto) {
		log.info("PUT /api/schedules/{} - Updating schedule", id);
		
		WorkSchedule workSchedule = convertToEntity(dto);
		WorkSchedule updated = workScheduleService.updateSchedule(id, workSchedule);

		log.info("Schedule updated successfully with ID: {}", updated.getId());
		return ResponseEntity.ok(convertToDTO(updated));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteSchedule(@PathVariable UUID id) {
		log.info("DELETE /api/schedules/{} - Deleting schedule", id);
		
		workScheduleService.deleteSchedule(id);
		
		log.info("Schedule deleted successfully with ID: {}", id);
		return ResponseEntity.noContent().build();
	}

	private WorkScheduleDTO convertToDTO(WorkSchedule schedule) {
		WorkScheduleDTO dto = new WorkScheduleDTO();
		dto.setId(schedule.getId());
		dto.setDate(schedule.getDate());
		dto.setShift(schedule.getShift());
		dto.setWorkCenter(schedule.getWorkCenter());
		dto.setSalesOrder(schedule.getSalesOrder());
		dto.setItem(schedule.getItem());
		dto.setProductionOrder(schedule.getProductionOrder());
		dto.setProduct(schedule.getProduct());
		dto.setQuantity(schedule.getQuantity());
		dto.setTimeInMinutes(schedule.getTimeInMinutes());
		return dto;
	}
	
	private WorkSchedule convertToEntity(WorkScheduleDTO dto) {
		WorkSchedule schedule = new WorkSchedule();
		schedule.setDate(dto.getDate());
		schedule.setShift(dto.getShift());
		schedule.setWorkCenter(dto.getWorkCenter());
		schedule.setSalesOrder(dto.getSalesOrder());
		schedule.setItem(dto.getItem());
		schedule.setProductionOrder(dto.getProductionOrder());
		schedule.setProduct(dto.getProduct());
		schedule.setQuantity(dto.getQuantity());
		schedule.setTimeInMinutes(dto.getTimeInMinutes());
		return schedule;
	}
}

