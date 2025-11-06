package com.workschedule.repository;

import com.workschedule.model.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, UUID> {

	Optional<WorkSchedule> findByProductionOrderAndShift(String productionOrder, Integer shift);

	@Query("SELECT w FROM WorkSchedule w WHERE w.date = :date")
	List<WorkSchedule> findByDate(@Param("date") LocalDate date);

	@Query("SELECT w FROM WorkSchedule w WHERE w.date = :date AND w.shift = :shift")
	List<WorkSchedule> findByDateAndShift(@Param("date") LocalDate date, @Param("shift") Integer shift);

	@Query("SELECT w FROM WorkSchedule w WHERE w.workCenter = :workCenter")
	List<WorkSchedule> findByWorkCenter(@Param("workCenter") String workCenter);

	@Query("SELECT w FROM WorkSchedule w WHERE w.date = :date AND w.workCenter = :workCenter")
	List<WorkSchedule> findByDateAndWorkCenter(@Param("date") LocalDate date, @Param("workCenter") String workCenter);
}

