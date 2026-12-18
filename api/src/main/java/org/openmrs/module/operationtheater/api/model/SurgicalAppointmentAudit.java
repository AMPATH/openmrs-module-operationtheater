package org.openmrs.module.operationtheater.api.model;

import org.openmrs.User;

import java.util.Date;
import java.util.UUID;

/**
 * One change to a surgical appointment: what changed, by whom and when. Written on every save that
 * changes it.
 */
public class SurgicalAppointmentAudit {
	
	/** The audited fields, in the order of {@link #auditedValues}. */
	public static final String[] AUDITED = { "status", "surgicalBlock", "actualStartDatetime", "actualEndDatetime", "notes",
	        "sortWeight", "voided" };
	
	/**
	 * The appointment's audited values; take them before changing it, with setValuesBeforeChange.
	 */
	public static Object[] auditedValues(SurgicalAppointment a) {
		return new Object[] { a.getStatus(), a.getSurgicalBlock() == null ? null : a.getSurgicalBlock().getUuid(),
		        a.getActualStartDatetime(), a.getActualEndDatetime(), a.getNotes(), a.getSortWeight(), a.getVoided() };
	}
	
	private Integer id;
	
	private String uuid = UUID.randomUUID().toString();
	
	private SurgicalAppointment surgicalAppointment;
	
	/**
	 * CREATED, MOVED, STATUS_CHANGED, CANCELLED, VOIDED or UPDATED: the most telling of the changes.
	 */
	private String action;
	
	/** The changes, one per line, as "field: old -> new". */
	private String changes;
	
	private User creator;
	
	private Date dateCreated;
	
	public Integer getId() {
		return id;
	}
	
	public void setId(Integer id) {
		this.id = id;
	}
	
	public String getUuid() {
		return uuid;
	}
	
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	
	public SurgicalAppointment getSurgicalAppointment() {
		return surgicalAppointment;
	}
	
	public void setSurgicalAppointment(SurgicalAppointment surgicalAppointment) {
		this.surgicalAppointment = surgicalAppointment;
	}
	
	public String getAction() {
		return action;
	}
	
	public void setAction(String action) {
		this.action = action;
	}
	
	public String getChanges() {
		return changes;
	}
	
	public void setChanges(String changes) {
		this.changes = changes;
	}
	
	public User getCreator() {
		return creator;
	}
	
	public void setCreator(User creator) {
		this.creator = creator;
	}
	
	public Date getDateCreated() {
		return dateCreated;
	}
	
	public void setDateCreated(Date dateCreated) {
		this.dateCreated = dateCreated;
	}
}
