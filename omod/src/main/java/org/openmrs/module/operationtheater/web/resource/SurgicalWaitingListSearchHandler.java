package org.openmrs.module.operationtheater.web.resource;

import org.openmrs.module.operationtheater.api.service.SurgicalAppointmentService;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.resource.api.PageableResult;
import org.openmrs.module.webservices.rest.web.resource.api.SearchConfig;
import org.openmrs.module.webservices.rest.web.resource.api.SearchHandler;
import org.openmrs.module.webservices.rest.web.resource.api.SearchQuery;
import org.openmrs.module.webservices.rest.web.resource.impl.EmptySearchResult;
import org.openmrs.module.webservices.rest.web.resource.impl.NeedsPaging;
import org.openmrs.module.webservices.rest.web.response.ResponseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * The waiting list: GET surgicalAppointment?waitingList=true returns the requests not yet placed in a block, oldest
 * first.
 */
@Component
public class SurgicalWaitingListSearchHandler implements SearchHandler {
	
	@Autowired
	@Qualifier("surgicalAppointmentService")
	SurgicalAppointmentService surgicalAppointmentService;
	
	private final SearchConfig searchConfig = new SearchConfig("surgicalWaitingList",
	        RestConstants.VERSION_1 + "/surgicalAppointment", Arrays.asList("1.10.*  - 9.*"),
	        new SearchQuery.Builder("Allows you to find the surgery requests waiting for a block, oldest first")
	                .withRequiredParameters("waitingList").build());
	
	@Override
	public SearchConfig getSearchConfig() {
		return searchConfig;
	}
	
	@Override
	public PageableResult search(RequestContext requestContext) throws ResponseException {
		if (!"true".equalsIgnoreCase(requestContext.getRequest().getParameter("waitingList"))) {
			return new EmptySearchResult();
		}
		return new NeedsPaging<>(surgicalAppointmentService.getWaitingList(), requestContext);
	}
}
