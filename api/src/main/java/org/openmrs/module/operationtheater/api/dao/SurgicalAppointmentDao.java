package org.openmrs.module.operationtheater.api.dao;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.openmrs.Patient;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointment;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAttribute;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

public class SurgicalAppointmentDao {
	
	private SessionFactory sessionFactory;
	
	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	public SurgicalAppointment save(SurgicalAppointment surgicalAppointment) {
		Session session = sessionFactory.getCurrentSession();
		session.saveOrUpdate(surgicalAppointment);
		session.flush();
		return surgicalAppointment;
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
