package com.workschedule.service;

import com.workschedule.model.WorkSchedule;
import com.workschedule.repository.WorkScheduleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
					existingSchedule.setDate(workSchedule.getDate());
					existingSchedule.setWorkCenter(workSchedule.getWorkCenter());
					existingSchedule.setSalesOrder(workSchedule.getSalesOrder());
					existingSchedule.setItem(workSchedule.getItem());
					existingSchedule.setProduct(workSchedule.getProduct());
					existingSchedule.setQuantity(workSchedule.getQuantity());
					existingSchedule.setTimeInMinutes(workSchedule.getTimeInMinutes());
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
}

