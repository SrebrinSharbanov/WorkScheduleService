package com.workschedule.service;

import com.workschedule.model.WorkSchedule;
import com.workschedule.repository.WorkScheduleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class WorkScheduleService {

	private final WorkScheduleRepository workScheduleRepository;

	@Autowired
	public WorkScheduleService(WorkScheduleRepository workScheduleRepository) {
		this.workScheduleRepository = workScheduleRepository;
	}

	@Transactional
	public WorkSchedule saveOrUpdateWorkSchedule(WorkSchedule workSchedule) {
		log.debug("Saving or updating work schedule with production order: {} and shift: {}", 
				workSchedule.getProductionOrder(), workSchedule.getShift());

		return workScheduleRepository.findByProductionOrderAndShift(
				workSchedule.getProductionOrder(), 
				workSchedule.getShift())
				.map(existingSchedule -> {
					log.debug("Updating existing schedule with production order: {} and shift: {}", 
							workSchedule.getProductionOrder(), workSchedule.getShift());
					updateScheduleFields(existingSchedule, workSchedule);
					return workScheduleRepository.save(existingSchedule);
				})
				.orElseGet(() -> {
					log.debug("Creating new schedule with production order: {} and shift: {}", 
							workSchedule.getProductionOrder(), workSchedule.getShift());
					return workScheduleRepository.save(workSchedule);
				});
	}

	@Transactional
	public List<WorkSchedule> saveAll(List<WorkSchedule> workSchedules) {
		log.info("Saving {} work schedules", workSchedules.size());
		return workScheduleRepository.saveAll(workSchedules);
	}

	public List<WorkSchedule> findByDate(LocalDate date) {
		log.debug("Finding schedules by date: {}", date);
		return workScheduleRepository.findByDate(date);
	}

	public List<WorkSchedule> findByDateAndShift(LocalDate date, Integer shift) {
		log.debug("Finding schedules by date: {} and shift: {}", date, shift);
		return workScheduleRepository.findByDateAndShift(date, shift);
	}

	public List<WorkSchedule> findByWorkCenter(String workCenter) {
		log.debug("Finding schedules by work center: {}", workCenter);
		return workScheduleRepository.findByWorkCenter(workCenter);
	}

	public List<WorkSchedule> findByDateAndWorkCenter(LocalDate date, String workCenter) {
		log.debug("Finding schedules by date: {} and work center: {}", date, workCenter);
		return workScheduleRepository.findByDateAndWorkCenter(date, workCenter);
	}

	public List<WorkSchedule> findAll() {
		log.debug("Finding all schedules");
		return workScheduleRepository.findAll();
	}
	
	public Optional<WorkSchedule> findById(UUID id) {
		log.debug("Finding schedule by ID: {}", id);
		return workScheduleRepository.findById(id);
	}
	
	@Transactional
	public WorkSchedule createSchedule(WorkSchedule workSchedule) {
		log.info("Creating new work schedule with production order: {} and shift: {}", 
				workSchedule.getProductionOrder(), workSchedule.getShift());
		
		Optional<WorkSchedule> existing = workScheduleRepository.findByProductionOrderAndShift(
				workSchedule.getProductionOrder(), workSchedule.getShift());
		
		if (existing.isPresent()) {
			log.warn("Schedule with production order {} and shift {} already exists. Use update instead.", 
					workSchedule.getProductionOrder(), workSchedule.getShift());
			throw new IllegalArgumentException("Schedule with production order " + workSchedule.getProductionOrder() 
					+ " and shift " + workSchedule.getShift() + " already exists");
		}
		
		workSchedule.setCreatedAt(LocalDateTime.now());
		workSchedule.setUpdatedAt(LocalDateTime.now());
		WorkSchedule saved = workScheduleRepository.save(workSchedule);
		log.info("Work schedule created successfully with ID: {}", saved.getId());
		return saved;
	}
	
	@Transactional
	public WorkSchedule updateSchedule(UUID id, WorkSchedule workSchedule) {
		log.info("Updating work schedule with ID: {}", id);
		
		WorkSchedule existing = workScheduleRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Work schedule not found with ID: " + id));
		
		updateScheduleFields(existing, workSchedule);
		existing.setShift(workSchedule.getShift());
		existing.setProductionOrder(workSchedule.getProductionOrder());
		existing.setUpdatedAt(LocalDateTime.now());
		
		WorkSchedule updated = workScheduleRepository.save(existing);
		log.info("Work schedule updated successfully with ID: {}", updated.getId());
		return updated;
	}
	
	private void updateScheduleFields(WorkSchedule existing, WorkSchedule source) {
		existing.setDate(source.getDate());
		existing.setWorkCenter(source.getWorkCenter());
		existing.setSalesOrder(source.getSalesOrder());
		existing.setItem(source.getItem());
		existing.setProduct(source.getProduct());
		existing.setQuantity(source.getQuantity());
		existing.setTimeInMinutes(source.getTimeInMinutes());
	}
	
	@Transactional
	public void deleteSchedule(UUID id) {
		log.info("Deleting work schedule with ID: {}", id);
		
		if (!workScheduleRepository.existsById(id)) {
			throw new IllegalArgumentException("Work schedule not found with ID: " + id);
		}
		
		workScheduleRepository.deleteById(id);
		log.info("Work schedule deleted successfully with ID: {}", id);
	}
}

