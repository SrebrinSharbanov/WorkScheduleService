package com.workschedule.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class WorkScheduleDTO {

	private UUID id;
	private LocalDate date;
	private Integer shift;
	private String workCenter;
	private String salesOrder;
	private Integer item;
	private String productionOrder;
	private String product;
	private Integer quantity;
	private Integer timeInMinutes;
}

