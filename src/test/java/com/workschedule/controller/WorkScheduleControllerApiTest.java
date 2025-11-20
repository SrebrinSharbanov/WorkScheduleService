package com.workschedule.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.workschedule.dto.WorkScheduleDTO;
import com.workschedule.model.WorkSchedule;
import com.workschedule.service.WorkScheduleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WorkScheduleController.class)
class WorkScheduleControllerApiTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private WorkScheduleService workScheduleService;

	@Autowired
	private ObjectMapper objectMapper;

	private WorkSchedule testSchedule;
	private WorkScheduleDTO testScheduleDTO;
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

		testScheduleDTO = new WorkScheduleDTO();
		testScheduleDTO.setId(testScheduleId);
		testScheduleDTO.setDate(LocalDate.now());
		testScheduleDTO.setShift(1);
		testScheduleDTO.setWorkCenter("1001");
		testScheduleDTO.setSalesOrder("40051012");
		testScheduleDTO.setItem(10);
		testScheduleDTO.setProductionOrder("1441225");
		testScheduleDTO.setProduct("80001234");
		testScheduleDTO.setQuantity(10000);
		testScheduleDTO.setTimeInMinutes(480);
	}

	@Test
	void testGetSchedules() throws Exception {
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleService.findAll()).thenReturn(schedules);

		mockMvc.perform(get("/api/schedules"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].id").value(testScheduleId.toString()))
				.andExpect(jsonPath("$[0].productionOrder").value("1441225"));

		verify(workScheduleService, times(1)).findAll();
	}

	@Test
	void testGetSchedulesWithDateFilter() throws Exception {
		LocalDate date = LocalDate.now();
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleService.findByDate(date)).thenReturn(schedules);

		mockMvc.perform(get("/api/schedules")
				.param("date", date.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].productionOrder").value("1441225"));

		verify(workScheduleService, times(1)).findByDate(date);
	}

	@Test
	void testGetSchedulesWithDateAndShiftFilter() throws Exception {
		LocalDate date = LocalDate.now();
		Integer shift = 1;
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleService.findByDateAndShift(date, shift)).thenReturn(schedules);

		mockMvc.perform(get("/api/schedules")
				.param("date", date.toString())
				.param("shift", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].shift").value(1));

		verify(workScheduleService, times(1)).findByDateAndShift(date, shift);
	}

	@Test
	void testGetSchedulesWithWorkCenterFilter() throws Exception {
		String workCenter = "1001";
		List<WorkSchedule> schedules = Arrays.asList(testSchedule);
		when(workScheduleService.findByWorkCenter(workCenter)).thenReturn(schedules);

		mockMvc.perform(get("/api/schedules")
				.param("workCenter", workCenter))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[0].workCenter").value("1001"));

		verify(workScheduleService, times(1)).findByWorkCenter(workCenter);
	}

	@Test
	void testGetScheduleById() throws Exception {
		when(workScheduleService.findById(testScheduleId)).thenReturn(Optional.of(testSchedule));

		mockMvc.perform(get("/api/schedules/{id}", testScheduleId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(testScheduleId.toString()))
				.andExpect(jsonPath("$.productionOrder").value("1441225"));

		verify(workScheduleService, times(1)).findById(testScheduleId);
	}

	@Test
	void testGetScheduleByIdNotFound() throws Exception {
		when(workScheduleService.findById(testScheduleId)).thenReturn(Optional.empty());

		mockMvc.perform(get("/api/schedules/{id}", testScheduleId))
				.andExpect(status().isNotFound());

		verify(workScheduleService, times(1)).findById(testScheduleId);
	}

	@Test
	void testCreateSchedule() throws Exception {
		WorkScheduleDTO createDTO = new WorkScheduleDTO();
		createDTO.setDate(LocalDate.now());
		createDTO.setShift(1);
		createDTO.setWorkCenter("1001");
		createDTO.setProductionOrder("1441225");
		createDTO.setProduct("80001234");
		createDTO.setQuantity(10000);

		when(workScheduleService.createSchedule(any(WorkSchedule.class))).thenReturn(testSchedule);

		mockMvc.perform(post("/api/schedules")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createDTO)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(testScheduleId.toString()))
				.andExpect(jsonPath("$.productionOrder").value("1441225"));

		verify(workScheduleService, times(1)).createSchedule(any(WorkSchedule.class));
	}

	@Test
	void testCreateScheduleDuplicate() throws Exception {
		WorkScheduleDTO createDTO = new WorkScheduleDTO();
		createDTO.setProductionOrder("1441225");
		createDTO.setShift(1);

		when(workScheduleService.createSchedule(any(WorkSchedule.class)))
				.thenThrow(new IllegalArgumentException("Schedule with production order 1441225 and shift 1 already exists"));

		mockMvc.perform(post("/api/schedules")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(createDTO)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Schedule with production order 1441225 and shift 1 already exists"));

		verify(workScheduleService, times(1)).createSchedule(any(WorkSchedule.class));
	}

	@Test
	void testUpdateSchedule() throws Exception {
		WorkScheduleDTO updateDTO = new WorkScheduleDTO();
		updateDTO.setDate(LocalDate.now().plusDays(1));
		updateDTO.setShift(2);
		updateDTO.setWorkCenter("1002");
		updateDTO.setProductionOrder("1441225");
		updateDTO.setProduct("80001234");
		updateDTO.setQuantity(20000);

		when(workScheduleService.updateSchedule(eq(testScheduleId), any(WorkSchedule.class)))
				.thenReturn(testSchedule);

		mockMvc.perform(put("/api/schedules/{id}", testScheduleId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateDTO)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(testScheduleId.toString()));

		verify(workScheduleService, times(1)).updateSchedule(eq(testScheduleId), any(WorkSchedule.class));
	}

	@Test
	void testUpdateScheduleNotFound() throws Exception {
		WorkScheduleDTO updateDTO = new WorkScheduleDTO();
		updateDTO.setProductionOrder("PO456");

		when(workScheduleService.updateSchedule(eq(testScheduleId), any(WorkSchedule.class)))
				.thenThrow(new IllegalArgumentException("Work schedule not found with ID: " + testScheduleId));

		mockMvc.perform(put("/api/schedules/{id}", testScheduleId)
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(updateDTO)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Work schedule not found with ID: " + testScheduleId));

		verify(workScheduleService, times(1)).updateSchedule(eq(testScheduleId), any(WorkSchedule.class));
	}

	@Test
	void testDeleteSchedule() throws Exception {
		doNothing().when(workScheduleService).deleteSchedule(testScheduleId);

		mockMvc.perform(delete("/api/schedules/{id}", testScheduleId))
				.andExpect(status().isNoContent());

		verify(workScheduleService, times(1)).deleteSchedule(testScheduleId);
	}

	@Test
	void testDeleteScheduleNotFound() throws Exception {
		doThrow(new IllegalArgumentException("Work schedule not found with ID: " + testScheduleId))
				.when(workScheduleService).deleteSchedule(testScheduleId);

		mockMvc.perform(delete("/api/schedules/{id}", testScheduleId))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Work schedule not found with ID: " + testScheduleId));

		verify(workScheduleService, times(1)).deleteSchedule(testScheduleId);
	}
}

