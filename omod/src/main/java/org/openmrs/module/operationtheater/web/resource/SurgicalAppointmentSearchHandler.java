package org.openmrs.module.operationtheater.web.resource;

import org.openmrs.Patient;
import org.openmrs.api.context.Context;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointment;
import org.openmrs.module.operationtheater.api.service.SurgicalAppointmentService;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.resource.api.PageableResult;
import org.openmrs.module.webservices.rest.web.resource.api.SearchConfig;
import org.openmrs.module.webservices.rest.web.resource.api.SearchHandler;
import org.openmrs.module.webservices.rest.web.resource.api.SearchQuery;
import org.openmrs.module.webservices.rest.web.resource.impl.EmptySearchResult;
import org.openmrs.module.webservices.rest.web.resource.impl.NeedsPaging;
import org.openmrs.module.webservices.rest.web.response.InvalidSearchException;
import org.openmrs.module.webservices.rest.web.response.ResponseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Finds a patient's surgical appointments: GET surgicalAppointment?patient=uuid, optionally bounded
 * by the block's start with startDatetime and endDatetime, in the format the surgical block search
 * uses.
 */
@Component
public class SurgicalAppointmentSearchHandler implements SearchHandler {
	
	private static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS";
	
	@Autowired
	@Qualifier("surgicalAppointmentService")
	SurgicalAppointmentService surgicalAppointmentService;
	
	private final SearchConfig searchConfig = new SearchConfig("surgicalAppointmentsForPatient",
	        RestConstants.VERSION_1 + "/surgicalAppointment", Arrays.asList("1.10.*  - 9.*"),
	        new SearchQuery.Builder("Allows you to find a patient's surgical appointments, earliest block first")
	                .withRequiredParameters("patient").withOptionalParameters("startDatetime", "endDatetime").build());
	
	@Override
	public SearchConfig getSearchConfig() {
		return searchConfig;
	}
	
	@Override
	public PageableResult search(RequestContext requestContext) throws ResponseException {
		String patientUuid = requestContext.getRequest().getParameter("patient");
		Patient patient = Context.getPatientService().getPatientByUuid(patientUuid);
		if (patient == null) {
			return new EmptySearchResult();
		}
		Date from = parse(requestContext.getRequest().getParameter("startDatetime"));
		Date to = parse(requestContext.getRequest().getParameter("endDatetime"));
		List<SurgicalAppointment> results = surgicalAppointmentService.getSurgicalAppointmentsForPatient(patient, from, to);
		return new NeedsPaging<>(results, requestContext);
	}
	
	private static Date parse(String value) {
		if (value == null || value.isEmpty()) {
			return null;
		}
		try {
			return new SimpleDateFormat(DATE_FORMAT).parse(value);
		}
		catch (ParseException e) {
			throw new InvalidSearchException("Dates must be in the format " + DATE_FORMAT + ": " + value);
		}
	}
}
