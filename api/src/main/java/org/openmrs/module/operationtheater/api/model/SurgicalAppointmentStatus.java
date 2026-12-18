package org.openmrs.module.operationtheater.api.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The statuses a surgical appointment may have: the case lifecycle from request to completion, plus
 * postponed and cancelled. The check ignores case, as older appointments were saved as "Completed".
 */
public final class SurgicalAppointmentStatus {
	
	public static final List<String> ALLOWED = Collections.unmodifiableList(Arrays.asList("REQUESTED", "SCHEDULED",
	    "CONFIRMED", "CHECKED_IN", "IN_THEATRE", "IN_RECOVERY", "COMPLETED", "POSTPONED", "CANCELLED"));
	
	private SurgicalAppointmentStatus() {
	}
	
	/**
	 * A missing status is allowed: the appointment was saved before statuses were checked, or has none
	 * yet.
	 */
	public static boolean isAllowed(String status) {
		return status == null || ALLOWED.contains(status.trim().toUpperCase());
	}
}
