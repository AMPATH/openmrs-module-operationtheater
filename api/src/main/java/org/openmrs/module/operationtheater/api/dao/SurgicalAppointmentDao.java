package org.openmrs.module.operationtheater.api.dao;

import org.hibernate.Criteria;
import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.openmrs.Patient;
import org.openmrs.api.context.Context;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAudit;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointment;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAttribute;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class SurgicalAppointmentDao {
	
	private SessionFactory sessionFactory;
	
	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	public SurgicalAppointment save(SurgicalAppointment surgicalAppointment) {
		Session session = sessionFactory.getCurrentSession();
		// Values taken before the change, else as stored; the stored ones are already
		// new if the session was flushed.
		Object[] before = surgicalAppointment.getValuesBeforeChange();
		if (before == null && surgicalAppointment.getId() != null) {
			before = storedValues(session, surgicalAppointment.getId());
		}
		surgicalAppointment.setValuesBeforeChange(null);
		session.saveOrUpdate(surgicalAppointment);
		SurgicalAppointmentAudit audit = audit(surgicalAppointment, before);
		if (audit != null) {
			session.save(audit);
		}
		session.flush();
		return surgicalAppointment;
	}
	
	/**
	 * The appointment's values as stored, before this save. The query must not flush the session, or it
	 * would read the new values.
	 */
	private Object[] storedValues(Session session, Integer id) {
		FlushMode mode = session.getHibernateFlushMode();
		session.setHibernateFlushMode(FlushMode.MANUAL);
		try {
			return (Object[]) session
			        .createQuery("select a.status, b.uuid, a.actualStartDatetime, a.actualEndDatetime, a.notes, "
			                + "a.sortWeight, a.voided from SurgicalAppointment a left join a.surgicalBlock b where a.id = :id")
			        .setParameter("id", id).uniqueResult();
		}
		finally {
			session.setHibernateFlushMode(mode);
		}
	}
	
	/** The audit row for this save, or null when nothing audited changed. */
	static SurgicalAppointmentAudit audit(SurgicalAppointment appointment, Object[] before) {
		Object[] after = SurgicalAppointmentAudit.auditedValues(appointment);
		List<String> changes = new ArrayList<String>();
		String action;
		if (before == null) {
			action = "CREATED";
			changes.add("status: " + show(after[0]));
			changes.add("surgicalBlock: " + show(after[1]));
		} else {
			String[] audited = SurgicalAppointmentAudit.AUDITED;
			for (int i = 0; i < audited.length; i++) {
				if (!same(before[i], after[i])) {
					changes.add(audited[i] + ": " + show(before[i]) + " -> " + show(after[i]));
				}
			}
			if (changes.isEmpty()) {
				return null;
			}
			action = actionFor(before, after);
		}
		SurgicalAppointmentAudit audit = new SurgicalAppointmentAudit();
		audit.setSurgicalAppointment(appointment);
		audit.setAction(action);
		String text = String.join("\n", changes);
		audit.setChanges(text.length() > 1024 ? text.substring(0, 1021) + "..." : text);
		audit.setCreator(Context.getAuthenticatedUser());
		audit.setDateCreated(new Date());
		return audit;
	}
	
	private static String actionFor(Object[] before, Object[] after) {
		if (Boolean.TRUE.equals(after[6]) && !Boolean.TRUE.equals(before[6])) {
			return "VOIDED";
		}
		if (!same(before[0], after[0])) {
			return "CANCELLED".equalsIgnoreCase(String.valueOf(after[0])) ? "CANCELLED" : "STATUS_CHANGED";
		}
		if (!same(before[1], after[1])) {
			return "MOVED";
		}
		return "UPDATED";
	}
	
	/**
	 * Dates compare by instant: the stored one is a Timestamp, the new one a Date.
	 */
	private static boolean same(Object a, Object b) {
		if (a instanceof Date && b instanceof Date) {
			return ((Date) a).getTime() == ((Date) b).getTime();
		}
		return Objects.equals(a, b);
	}
	
	private static String show(Object value) {
		if (value == null) {
			return "-";
		}
		if (value instanceof Date) {
			return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").format((Date) value);
		}
		return String.valueOf(value);
	}
	
	/** The appointment's changes, oldest first. */
	public List<SurgicalAppointmentAudit> getHistory(SurgicalAppointment appointment) {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(SurgicalAppointmentAudit.class);
		criteria.add(Restrictions.eq("surgicalAppointment", appointment));
		criteria.addOrder(Order.asc("dateCreated"));
		criteria.addOrder(Order.asc("id"));
		return criteria.list();
	}
	
	public List<SurgicalAppointment> getOverlappingActualTimeEntriesForAppointment(SurgicalAppointment surgicalAppointment) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(SurgicalAppointment.class, "surgicalAppointment");
		criteria.createAlias("surgicalAppointment.surgicalBlock", "surgicalBlock");
		criteria.add(Restrictions.lt("actualStartDatetime", surgicalAppointment.getActualEndDatetime()));
		criteria.add(Restrictions.gt("actualEndDatetime", surgicalAppointment.getActualStartDatetime()));
		criteria.add(Restrictions.eq("surgicalBlock.location", surgicalAppointment.getSurgicalBlock().getLocation()));
		criteria.add(Restrictions.not(Restrictions.in("status", new String[] { "POSTPONED", "CANCELLED" })));
		if (surgicalAppointment.getId() != null) {
			criteria.add(Restrictions.ne("surgicalAppointment.id", surgicalAppointment.getId()));
		}
		criteria.add(Restrictions.eq("voided", false));
		return criteria.list();
	}
	
	/**
	 * The patient's appointments in blocks that are not voided, earliest block first. With from or to,
	 * only blocks starting in that range; either may be null.
	 */
	public List<SurgicalAppointment> getSurgicalAppointmentsForPatient(Patient patient, Date from, Date to) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(SurgicalAppointment.class, "surgicalAppointment");
		criteria.createAlias("surgicalAppointment.surgicalBlock", "surgicalBlock");
		criteria.add(Restrictions.eq("surgicalAppointment.patient", patient));
		criteria.add(Restrictions.eq("surgicalAppointment.voided", false));
		criteria.add(Restrictions.eq("surgicalBlock.voided", false));
		if (from != null) {
			criteria.add(Restrictions.ge("surgicalBlock.startDatetime", from));
		}
		if (to != null) {
			criteria.add(Restrictions.le("surgicalBlock.startDatetime", to));
		}
		criteria.addOrder(Order.asc("surgicalBlock.startDatetime"));
		criteria.addOrder(Order.asc("surgicalAppointment.sortWeight"));
		return criteria.list();
	}
	
	/** Appointments with no block that are requested (or have no status), not voided, oldest first. */
	public List<SurgicalAppointment> getWaitingList() {
		Criteria criteria = sessionFactory.getCurrentSession().createCriteria(SurgicalAppointment.class,
		    "surgicalAppointment");
		criteria.add(Restrictions.isNull("surgicalAppointment.surgicalBlock"));
		criteria.add(Restrictions.eq("surgicalAppointment.voided", false));
		criteria.add(Restrictions.or(Restrictions.isNull("surgicalAppointment.status"),
		    Restrictions.eq("surgicalAppointment.status", "REQUESTED").ignoreCase()));
		criteria.addOrder(Order.asc("surgicalAppointment.dateCreated"));
		criteria.addOrder(Order.asc("surgicalAppointment.id"));
		return criteria.list();
	}
	
	public SurgicalAppointment getSurgicalAppointmentByUuid(String uuid) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(SurgicalAppointment.class, "surgicalAppointment");
		criteria.add(Restrictions.eq("voided", false));
		criteria.add(Restrictions.eq("uuid", uuid));
		return (SurgicalAppointment) criteria.uniqueResult();
	}
	
	public SurgicalAppointmentAttribute getSurgicalAppointmentAttributeByUuid(String uuid) {
		Session session = sessionFactory.getCurrentSession();
		Criteria criteria = session.createCriteria(SurgicalAppointmentAttribute.class, "surgicalAppointmentAttribute");
		criteria.add(Restrictions.eq("voided", false));
		criteria.add(Restrictions.eq("uuid", uuid));
		return (SurgicalAppointmentAttribute) criteria.uniqueResult();
	}
}
