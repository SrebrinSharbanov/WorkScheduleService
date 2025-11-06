package com.workschedule.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_schedules", uniqueConstraints = {
	@UniqueConstraint(columnNames = {"production_order", "shift"})
})
@Getter
@Setter
@ToString
public class WorkSchedule extends BaseEntity {

	@Column(name = "schedule_date", nullable = false)
	private LocalDate date;

	@Column(name = "shift", nullable = false)
	private Integer shift;

	@Column(name = "work_center", nullable = false, length = 10)
	private String workCenter;

	@Column(name = "sales_order", length = 50)
	private String salesOrder;

	@Column(name = "item")
	private Integer item;

	@Column(name = "production_order", nullable = false, length = 50)
	private String productionOrder;

	@Column(name = "product", length = 50)
	private String product;

	@Column(name = "quantity")
	private Integer quantity;

	@Column(name = "time_minutes")
	private Integer timeInMinutes;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

    public WorkSchedule() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}

