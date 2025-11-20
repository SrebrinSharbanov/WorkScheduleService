package com.workschedule.repository;

import com.workschedule.model.WorkSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class WorkScheduleRepositoryIntegrationTest {

	@Autowired
	private WorkScheduleRepository workScheduleRepository;

	private WorkSchedule testSchedule1;
	private WorkSchedule testSchedule2;

	@BeforeEach
	void setUp() {
		workScheduleRepository.deleteAll();

		testSchedule1 = new WorkSchedule();
		testSchedule1.setDate(LocalDate.now());
		testSchedule1.setShift(1);
		testSchedule1.setWorkCenter("1001");
		testSchedule1.setSalesOrder("SO123");
		testSchedule1.setItem(1);
		testSchedule1.setProductionOrder("PO001");
		testSchedule1.setProduct("Product A");
		testSchedule1.setQuantity(100);
		testSchedule1.setTimeInMinutes(480);
		testSchedule1.setCreatedAt(LocalDateTime.now());
		testSchedule1.setUpdatedAt(LocalDateTime.now());

		testSchedule2 = new WorkSchedule();
		testSchedule2.setDate(LocalDate.now().plusDays(1));
		testSchedule2.setShift(2);
		testSchedule2.setWorkCenter("1002");
		testSchedule2.setSalesOrder("SO456");
		testSchedule2.setItem(2);
		testSchedule2.setProductionOrder("PO002");
		testSchedule2.setProduct("Product B");
		testSchedule2.setQuantity(200);
		testSchedule2.setTimeInMinutes(960);
		testSchedule2.setCreatedAt(LocalDateTime.now());
		testSchedule2.setUpdatedAt(LocalDateTime.now());
	}

	@Test
	void testSaveAndFindById() {
		WorkSchedule saved = workScheduleRepository.save(testSchedule1);
		assertNotNull(saved.getId());

		Optional<WorkSchedule> found = workScheduleRepository.findById(saved.getId());
		assertTrue(found.isPresent());
		assertEquals(testSchedule1.getProductionOrder(), found.get().getProductionOrder());
		assertEquals(testSchedule1.getShift(), found.get().getShift());
	}

	@Test
	void testFindByProductionOrderAndShift() {
		workScheduleRepository.save(testSchedule1);

		Optional<WorkSchedule> found = workScheduleRepository.findByProductionOrderAndShift(
				"PO001", 1);

		assertTrue(found.isPresent());
		assertEquals("PO001", found.get().getProductionOrder());
		assertEquals(1, found.get().getShift());
	}

	@Test
	void testFindByProductionOrderAndShiftNotFound() {
		Optional<WorkSchedule> found = workScheduleRepository.findByProductionOrderAndShift(
				"NONEXISTENT", 999);

		assertFalse(found.isPresent());
	}

	@Test
	void testFindByDate() {
		workScheduleRepository.save(testSchedule1);
		workScheduleRepository.save(testSchedule2);

		List<WorkSchedule> found = workScheduleRepository.findByDate(LocalDate.now());

		assertEquals(1, found.size());
		assertEquals("PO001", found.get(0).getProductionOrder());
	}

	@Test
	void testFindByDateAndShift() {
		workScheduleRepository.save(testSchedule1);
		workScheduleRepository.save(testSchedule2);

		List<WorkSchedule> found = workScheduleRepository.findByDateAndShift(
				LocalDate.now(), 1);

		assertEquals(1, found.size());
		assertEquals("PO001", found.get(0).getProductionOrder());
		assertEquals(1, found.get(0).getShift());
	}

	@Test
	void testFindByWorkCenter() {
		workScheduleRepository.save(testSchedule1);
		workScheduleRepository.save(testSchedule2);

		List<WorkSchedule> found = workScheduleRepository.findByWorkCenter("1001");

		assertEquals(1, found.size());
		assertEquals("1001", found.get(0).getWorkCenter());
	}

	@Test
	void testFindByDateAndWorkCenter() {
		workScheduleRepository.save(testSchedule1);
		workScheduleRepository.save(testSchedule2);

		List<WorkSchedule> found = workScheduleRepository.findByDateAndWorkCenter(
				LocalDate.now(), "1001");

		assertEquals(1, found.size());
		assertEquals("PO001", found.get(0).getProductionOrder());
		assertEquals("1001", found.get(0).getWorkCenter());
	}

	@Test
	void testDelete() {
		WorkSchedule saved = workScheduleRepository.save(testSchedule1);
		UUID id = saved.getId();

		workScheduleRepository.deleteById(id);

		Optional<WorkSchedule> found = workScheduleRepository.findById(id);
		assertFalse(found.isPresent());
	}

	@Test
	void testFindAll() {
		workScheduleRepository.save(testSchedule1);
		workScheduleRepository.save(testSchedule2);

		List<WorkSchedule> all = workScheduleRepository.findAll();

		assertEquals(2, all.size());
	}
}

