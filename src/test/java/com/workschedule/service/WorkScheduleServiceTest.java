package com.workschedule.service;

import com.workschedule.model.WorkSchedule;
import com.workschedule.repository.WorkScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkScheduleServiceTest {

	@Mock
	private WorkScheduleRepository workScheduleRepository;

	@InjectMocks
	private WorkScheduleService workScheduleService;

	private WorkSchedule testSchedule;
	private UUID testScheduleId;

	@BeforeEach
	void setUp() {
		testScheduleId = UUID.randomUUID();

		testSchedule = new WorkSchedule();
		testSchedule.setId(testScheduleId);
		testSchedule.setDate(LocalDate.now());
		testSchedule.setShift(1);
		testSchedule.setWorkCenter("1001");
		testSchedule.setSalesOrder("40051012");
		testSchedule.setItem(10);
		testSchedule.setProductionOrder("1441225");
		testSchedule.setProduct("80001234");
		testSchedule.setQuantity(10000);
		testSchedule.setTimeInMinutes(480);
		testSchedule.setCreatedAt(LocalDateTime.now());
		testSchedule.setUpdatedAt(LocalDateTime.now());
	}

	@Test
	void testFindAll() {
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleRepository.findAll()).thenReturn(schedules);

		List<WorkSchedule> result = workScheduleService.findAll();

		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(testSchedule.getId(), result.get(0).getId());
		verify(workScheduleRepository, times(1)).findAll();
	}

	@Test
	void testFindById() {
		when(workScheduleRepository.findById(testScheduleId)).thenReturn(Optional.of(testSchedule));

		Optional<WorkSchedule> result = workScheduleService.findById(testScheduleId);

		assertTrue(result.isPresent());
		assertEquals(testSchedule.getId(), result.get().getId());
		verify(workScheduleRepository, times(1)).findById(testScheduleId);
	}

	@Test
	void testFindByIdNotFound() {
		when(workScheduleRepository.findById(testScheduleId)).thenReturn(Optional.empty());

		Optional<WorkSchedule> result = workScheduleService.findById(testScheduleId);

		assertFalse(result.isPresent());
		verify(workScheduleRepository, times(1)).findById(testScheduleId);
	}

	@Test
	void testFindByDate() {
		LocalDate date = LocalDate.now();
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleRepository.findByDate(date)).thenReturn(schedules);

		List<WorkSchedule> result = workScheduleService.findByDate(date);

		assertNotNull(result);
		assertEquals(1, result.size());
		verify(workScheduleRepository, times(1)).findByDate(date);
	}

	@Test
	void testFindByDateAndShift() {
		LocalDate date = LocalDate.now();
		Integer shift = 1;
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleRepository.findByDateAndShift(date, shift)).thenReturn(schedules);

		List<WorkSchedule> result = workScheduleService.findByDateAndShift(date, shift);

		assertNotNull(result);
		assertEquals(1, result.size());
		verify(workScheduleRepository, times(1)).findByDateAndShift(date, shift);
	}

	@Test
	void testFindByWorkCenter() {
		String workCenter = "1001";
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleRepository.findByWorkCenter(workCenter)).thenReturn(schedules);

		List<WorkSchedule> result = workScheduleService.findByWorkCenter(workCenter);

		assertNotNull(result);
		assertEquals(1, result.size());
		verify(workScheduleRepository, times(1)).findByWorkCenter(workCenter);
	}

	@Test
	void testFindByDateAndWorkCenter() {
		LocalDate date = LocalDate.now();
		String workCenter = "1001";
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleRepository.findByDateAndWorkCenter(date, workCenter)).thenReturn(schedules);

		List<WorkSchedule> result = workScheduleService.findByDateAndWorkCenter(date, workCenter);

		assertNotNull(result);
		assertEquals(1, result.size());
		verify(workScheduleRepository, times(1)).findByDateAndWorkCenter(date, workCenter);
	}

	@Test
	void testCreateSchedule() {
		when(workScheduleRepository.findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift()))
				.thenReturn(Optional.empty());
		when(workScheduleRepository.save(any(WorkSchedule.class))).thenReturn(testSchedule);

		WorkSchedule result = workScheduleService.createSchedule(testSchedule);

		assertNotNull(result);
		assertEquals(testSchedule.getId(), result.getId());
		verify(workScheduleRepository, times(1)).findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift());
		verify(workScheduleRepository, times(1)).save(any(WorkSchedule.class));
	}

	@Test
	void testCreateScheduleDuplicate() {
		when(workScheduleRepository.findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift()))
				.thenReturn(Optional.of(testSchedule));

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
			workScheduleService.createSchedule(testSchedule);
		});

		assertTrue(exception.getMessage().contains("already exists"));
		verify(workScheduleRepository, times(1)).findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift());
		verify(workScheduleRepository, never()).save(any(WorkSchedule.class));
	}

	@Test
	void testUpdateSchedule() {
		WorkSchedule updatedSchedule = new WorkSchedule();
		updatedSchedule.setDate(LocalDate.now().plusDays(1));
		updatedSchedule.setShift(2);
		updatedSchedule.setWorkCenter("1002");
		updatedSchedule.setSalesOrder("40006523");
		updatedSchedule.setItem(20);
		updatedSchedule.setProductionOrder("1441254");
		updatedSchedule.setProduct("80006547");
		updatedSchedule.setQuantity(20000);
		updatedSchedule.setTimeInMinutes(960);

		when(workScheduleRepository.findById(testScheduleId)).thenReturn(Optional.of(testSchedule));
		when(workScheduleRepository.save(any(WorkSchedule.class))).thenAnswer(invocation -> {
			WorkSchedule saved = invocation.getArgument(0);
			assertEquals(updatedSchedule.getDate(), saved.getDate());
			assertEquals(updatedSchedule.getShift(), saved.getShift());
			assertEquals(updatedSchedule.getWorkCenter(), saved.getWorkCenter());
			assertEquals(updatedSchedule.getSalesOrder(), saved.getSalesOrder());
			assertEquals(updatedSchedule.getItem(), saved.getItem());
			assertEquals(updatedSchedule.getProductionOrder(), saved.getProductionOrder());
			assertEquals(updatedSchedule.getProduct(), saved.getProduct());
			assertEquals(updatedSchedule.getQuantity(), saved.getQuantity());
			assertEquals(updatedSchedule.getTimeInMinutes(), saved.getTimeInMinutes());
			assertNotNull(saved.getUpdatedAt());
			return saved;
		});

		WorkSchedule result = workScheduleService.updateSchedule(testScheduleId, updatedSchedule);

		assertNotNull(result);
		verify(workScheduleRepository, times(1)).findById(testScheduleId);
		verify(workScheduleRepository, times(1)).save(any(WorkSchedule.class));
	}

	@Test
	void testUpdateScheduleNotFound() {
		when(workScheduleRepository.findById(testScheduleId)).thenReturn(Optional.empty());

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
			workScheduleService.updateSchedule(testScheduleId, testSchedule);
		});

		assertTrue(exception.getMessage().contains("not found"));
		verify(workScheduleRepository, times(1)).findById(testScheduleId);
		verify(workScheduleRepository, never()).save(any(WorkSchedule.class));
	}

	@Test
	void testDeleteSchedule() {
		when(workScheduleRepository.existsById(testScheduleId)).thenReturn(true);
		doNothing().when(workScheduleRepository).deleteById(testScheduleId);

		workScheduleService.deleteSchedule(testScheduleId);

		verify(workScheduleRepository, times(1)).existsById(testScheduleId);
		verify(workScheduleRepository, times(1)).deleteById(testScheduleId);
	}

	@Test
	void testDeleteScheduleNotFound() {
		when(workScheduleRepository.existsById(testScheduleId)).thenReturn(false);

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
			workScheduleService.deleteSchedule(testScheduleId);
		});

		assertTrue(exception.getMessage().contains("not found"));
		verify(workScheduleRepository, times(1)).existsById(testScheduleId);
		verify(workScheduleRepository, never()).deleteById(any(UUID.class));
	}

	@Test
	void testSaveOrUpdateWorkScheduleNew() {
		when(workScheduleRepository.findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift()))
				.thenReturn(Optional.empty());
		when(workScheduleRepository.save(any(WorkSchedule.class))).thenReturn(testSchedule);

		WorkSchedule result = workScheduleService.saveOrUpdateWorkSchedule(testSchedule);

		assertNotNull(result);
		verify(workScheduleRepository, times(1)).findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift());
		verify(workScheduleRepository, times(1)).save(any(WorkSchedule.class));
	}

	@Test
	void testSaveOrUpdateWorkScheduleExisting() {
		WorkSchedule existingSchedule = new WorkSchedule();
		existingSchedule.setId(UUID.randomUUID());
		existingSchedule.setProductionOrder(testSchedule.getProductionOrder());
		existingSchedule.setShift(testSchedule.getShift());
		existingSchedule.setDate(LocalDate.now().minusDays(1));
		existingSchedule.setWorkCenter("OLD");

		when(workScheduleRepository.findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift()))
				.thenReturn(Optional.of(existingSchedule));
		when(workScheduleRepository.save(any(WorkSchedule.class))).thenAnswer(invocation -> {
			WorkSchedule saved = invocation.getArgument(0);
			assertEquals(testSchedule.getDate(), saved.getDate());
			assertEquals(testSchedule.getWorkCenter(), saved.getWorkCenter());
			assertEquals(testSchedule.getSalesOrder(), saved.getSalesOrder());
			assertEquals(testSchedule.getItem(), saved.getItem());
			assertEquals(testSchedule.getProduct(), saved.getProduct());
			assertEquals(testSchedule.getQuantity(), saved.getQuantity());
			assertEquals(testSchedule.getTimeInMinutes(), saved.getTimeInMinutes());
			return saved;
		});

		WorkSchedule result = workScheduleService.saveOrUpdateWorkSchedule(testSchedule);

		assertNotNull(result);
		verify(workScheduleRepository, times(1)).findByProductionOrderAndShift(
				testSchedule.getProductionOrder(), testSchedule.getShift());
		verify(workScheduleRepository, times(1)).save(any(WorkSchedule.class));
	}

	@Test
	void testSaveAll() {
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleRepository.saveAll(schedules)).thenReturn(schedules);

		List<WorkSchedule> result = workScheduleService.saveAll(schedules);

		assertNotNull(result);
		assertEquals(1, result.size());
		verify(workScheduleRepository, times(1)).saveAll(schedules);
	}
}

