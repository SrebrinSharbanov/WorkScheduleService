package com.workschedule.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.File;

@Getter
public class ScheduleFileProcessedEvent extends ApplicationEvent {

	private final File processedFile;
	private final int recordsProcessed;
	private final boolean success;

	public ScheduleFileProcessedEvent(Object source, File processedFile, int recordsProcessed, boolean success) {
		super(source);
		this.processedFile = processedFile;
		this.recordsProcessed = recordsProcessed;
		this.success = success;
	}
}

