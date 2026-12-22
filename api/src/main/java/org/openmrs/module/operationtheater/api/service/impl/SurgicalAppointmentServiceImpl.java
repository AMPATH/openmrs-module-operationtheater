package org.openmrs.module.operationtheater.api.service.impl;

import org.openmrs.Patient;
import org.openmrs.api.impl.BaseOpenmrsService;
import org.openmrs.module.operationtheater.api.dao.SurgicalAppointmentDao;
import org.openmrs.module.operationtheater.api.dao.SurgicalBlockDAO;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointment;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAttribute;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAudit;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentStatus;
import org.openmrs.module.operationtheater.api.model.SurgicalBlock;
import org.openmrs.module.operationtheater.api.service.SurgicalAppointmentService;
import org.openmrs.module.operationtheater.exception.ValidationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

public class SurgicalAppointmentServiceImpl extends BaseOpenmrsService implements SurgicalAppointmentService {
	
	private SurgicalAppointmentDao surgicalAppointmentDao;
	
	private SurgicalBlockDAO surgicalBlockDao;
	
	public void setSurgicalAppointmentDao(SurgicalAppointmentDao surgicalAppointmentDao) {
		this.surgicalAppointmentDao = surgicalAppointmentDao;
	}
	
	public void setSurgicalBlockDao(SurgicalBlockDAO surgicalBlockDao) {
		this.surgicalBlockDao = surgicalBlockDao;
	}
	
	@Override
	@Transactional
	public SurgicalAppointment save(SurgicalAppointment surgicalAppointment) {
		validateSurgicalAppointment(surgicalAppointment);
		if (surgicalAppointment.getSurgicalBlock() != null) {
			validatePatientForConflictingSurgicalAppointment(surgicalAppointment);
		}
		// NOTE: Surgery Order creation is handled in SurgicalBlockServiceImpl.save(),
		// which is the path taken by the OT client. If a future caller creates an
		// appointment directly through this method (e.g. POST
		// /ws/rest/v1/surgicalAppointment),
		// it will not receive a linked Surgery Order — that caller must be updated
		// to trigger order creation explicitly.
		return surgicalAppointmentDao.save(surgicalAppointment);
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<SurgicalAppointment> getWaitingList() {
		return surgicalAppointmentDao.getWaitingList();
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<SurgicalAppointmentAudit> getHistory(SurgicalAppointment surgicalAppointment) {
		return surgicalAppointmentDao.getHistory(surgicalAppointment);
	}
	
	@Override
	public void validateSurgicalAppointment(SurgicalAppointment surgicalAppointment) {
		if (!SurgicalAppointmentStatus.isAllowed(surgicalAppointment.getStatus())) {
			throw new ValidationException("Status " + surgicalAppointment.getStatus() + " is not allowed. Use one of "
			        + String.join(", ", SurgicalAppointmentStatus.ALLOWED));
		}
		if (surgicalAppointment.getSurgicalBlock() == null) {
			validateRequest(surgicalAppointment);
			return;
		}
		List<SurgicalAppointment> overlappingSurgicalAppointments = surgicalAppointmentDao
		        .getOverlappingActualTimeEntriesForAppointment(surgicalAppointment);
		if (overlappingSurgicalAppointments.size() > 0) {
			throw new ValidationException(
			        "Surgical Appointment has conflicting actual time with existing appointments in this OT");
		}
	}
	
	@Override
	@Transactional
	public SurgicalAppointment getSurgicalAppointmentByUuid(String uuid) {
		return surgicalAppointmentDao.getSurgicalAppointmentByUuid(uuid);
	}
	
	@Override
	@Transactional(readOnly = true)
	public List<SurgicalAppointment> getSurgicalAppointmentsForPatient(Patient patient, Date from, Date to) {
		return surgicalAppointmentDao.getSurgicalAppointmentsForPatient(patient, from, to);
	}
	
	@Override
	@Transactional
	public SurgicalAppointmentAttribute getSurgicalAppointmentAttributeByUuid(String uuid) {
		return surgicalAppointmentDao.getSurgicalAppointmentAttributeByUuid(uuid);
	}
	
	/**
	 * An appointment with no block is a request on the waiting list: it can only be requested or
	 * cancelled, and has no actual times.
	 */
	private void validateRequest(SurgicalAppointment request) {
		String status = request.getStatus();
		if (status != null && !"REQUESTED".equalsIgnoreCase(status) && !"CANCELLED".equalsIgnoreCase(status)) {
			throw new ValidationException(
			        "An appointment without a surgical block must be REQUESTED or CANCELLED, not " + status);
		}
		if (request.getActualStartDatetime() != null || request.getActualEndDatetime() != null) {
			throw new ValidationException("An appointment without a surgical block can't have actual times");
		}
	}
	
	private void validatePatientForConflictingSurgicalAppointment(SurgicalAppointment surgicalAppointment) {
		List<SurgicalAppointment> overlappingSurgicalAppointmentsForPatient = surgicalBlockDao
		        .getOverlappingSurgicalAppointmentsForPatient(surgicalAppointment.getSurgicalBlock().getStartDatetime(),
		            surgicalAppointment.getSurgicalBlock().getEndDatetime(), surgicalAppointment.getPatient(),
		            surgicalAppointment.getSurgicalBlock().getId());
		if (overlappingSurgicalAppointmentsForPatient.size() > 0) {
			SurgicalAppointment conflictingSurgicalAppointment = overlappingSurgicalAppointmentsForPatient.get(0);
			SurgicalBlock conflictingSurgicalBlock = conflictingSurgicalAppointment.getSurgicalBlock();
			throw new ValidationException(conflictingSurgicalAppointment.getPatient().getGivenName() + " "
			        + conflictingSurgicalAppointment.getPatient().getFamilyName() + " has conflicting appointment at "
			        + conflictingSurgicalBlock.getLocation().getDisplayString() + " with "
			        + conflictingSurgicalBlock.getProvider().getName());
		}
	}
}
