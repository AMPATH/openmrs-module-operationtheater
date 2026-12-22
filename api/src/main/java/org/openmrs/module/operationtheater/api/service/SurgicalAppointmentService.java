package org.openmrs.module.operationtheater.api.service;

import org.openmrs.Patient;
import org.openmrs.annotation.Authorized;
import org.openmrs.api.OpenmrsService;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointment;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAttribute;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAudit;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Transactional
public interface SurgicalAppointmentService extends OpenmrsService {
	
	@Authorized({ "Manage OT Schedules" })
	SurgicalAppointment save(SurgicalAppointment surgicalAppointment);
	
	@Authorized({ "View OT Schedules" })
	SurgicalAppointment getSurgicalAppointmentByUuid(String uuid);
	
	/**
	 * The patient's appointments in blocks that are not voided, earliest first; from and to, when
	 * given, bound the block's start.
	 */
	@Authorized({ "View OT Schedules" })
	List<SurgicalAppointment> getSurgicalAppointmentsForPatient(Patient patient, Date from, Date to);
	
	@Authorized({ "View OT Schedules" })
	SurgicalAppointmentAttribute getSurgicalAppointmentAttributeByUuid(String uuid);
	
	/**
	 * Who created, moved, changed or cancelled the appointment, and when: oldest first.
	 */
	@Authorized({ "View OT Schedules" })
	List<SurgicalAppointmentAudit> getHistory(SurgicalAppointment surgicalAppointment);
	
	void validateSurgicalAppointment(SurgicalAppointment surgicalAppointment);
	
	/**
	 * Requests waiting for a block: appointments with none that are requested, not cancelled or voided,
	 * oldest first.
	 */
	@Authorized({ "View OT Schedules" })
	List<SurgicalAppointment> getWaitingList();
}
