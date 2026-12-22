package org.openmrs.module.operationtheater.web.resource;

import org.codehaus.jackson.map.ObjectMapper;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.openmrs.module.webservices.rest.SimpleObject;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.annotation.RequestMethod;

import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class SurgicalAppointmentResourceIntegrationTest extends MainResourceControllerTest {
	
	@Override
	public String getURI() {
		return "surgicalAppointment";
	}
	
	@Override
	public String getUuid() {
		return "5580cddd-1111-66c8-8d3a-96dc33d109f1";
	}
	
	@Override
	public long getAllCount() {
		return 0;
	}
	
	@Rule
	public final ExpectedException exception = ExpectedException.none();
	
	@Before
	public void init() throws Exception {
		executeDataSet("SurgicalAppointments.xml");
	}
	
	@Test
	public void shouldSaveTheValidSurgicalAppointment() throws Exception {
		String json = "{\"patient\": {\"id\": 1}, \"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"},"
		        + " \"status\": \"Scheduled\", \"sortWeight\": 0, \"notes\": \"need more assistants\"}";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		SimpleObject surgicalAppointment = deserialize(handle(newPostRequest(getURI(), post)));
		
		assertNotNull(surgicalAppointment);
		assertNotNull(surgicalAppointment.get("id"));
		assertEquals("Scheduled", surgicalAppointment.get("status"));
		assertEquals("need more assistants", surgicalAppointment.get("notes"));
	}
	
	@Test
	public void shouldSaveTheValidSurgicalAppointmentWithAttributes() throws Exception {
		String json = "{\"patient\": {\"id\": 1}, \"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\" },"
		        + " \"status\": \"Scheduled\", \"sortWeight\": 0, \"notes\": \"need more assistants\""
		        + ", \"surgicalAppointmentAttributes\": [{\"value\": \"Surgery on left leg\", \"surgicalAppointmentAttributeType\": {\"id\": 1}}] }";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		SimpleObject surgicalAppointment = deserialize(handle(newPostRequest(getURI(), post)));
		
		assertNotNull(surgicalAppointment);
		assertNotNull(surgicalAppointment.get("id"));
		assertEquals("Scheduled", surgicalAppointment.get("status"));
		assertEquals("need more assistants", surgicalAppointment.get("notes"));
		
		java.util.List surgicalAppointmentAttributes = surgicalAppointment.get("surgicalAppointmentAttributes");
		LinkedHashMap<String, Object> surgicalAppointmentAttribute = (LinkedHashMap<String, Object>) surgicalAppointmentAttributes
		        .get(0);
		assertNotNull(surgicalAppointmentAttribute.get("id"));
		assertEquals("Surgery on left leg", surgicalAppointmentAttribute.get("value"));
	}
	
	@Test
	public void shouldUpdateTheSurgicalAppointment() throws Exception {
		String json = "{\"id\": \"1\", \"uuid\": \"5580cddd-1111-66c8-8d3a-96dc33d109f1\", \"patient\": {\"id\": 1},"
		        + " \"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"}, "
		        + "\"actualStartDatetime\": \"2017-05-11T10:20:00.000\", \"actualEndDatetime\": \"2017-05-11T11:30:00.000\","
		        + " \"status\": \"Completed\", \"sortWeight\": 0, \"notes\": \"need more assistants\"}";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		SimpleObject surgicalAppointment = deserialize(handle(newPostRequest(getURI() + "/" + getUuid(), post)));
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
		
		assertNotNull(surgicalAppointment);
		assertNotNull(surgicalAppointment.get("id"));
		assertEquals("1", surgicalAppointment.get("id").toString());
		assertEquals("5580cddd-1111-66c8-8d3a-96dc33d109f1", surgicalAppointment.get("uuid"));
		
		assertEquals(simpleDateFormat.parse("2017-05-11T10:20:00.000"),
		    simpleDateFormat.parse(surgicalAppointment.get("actualStartDatetime")));
		assertEquals(simpleDateFormat.parse("2017-05-11T11:30:00.000"),
		    simpleDateFormat.parse(surgicalAppointment.get("actualEndDatetime")));
		assertEquals("Completed", surgicalAppointment.get("status"));
		assertEquals("need more assistants", surgicalAppointment.get("notes"));
	}
	
	@Test
	public void shouldAddNewAttributesToExistingSurgicalAppointment() throws Exception {
		String json = "{\"id\": \"1\", \"uuid\": \"5580cddd-1111-66c8-8d3a-96dc33d109f1\", \"patient\": {\"id\": 1},"
		        + " \"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"}, "
		        + "\"actualStartDatetime\": \"2017-05-11T10:20:00.000\", \"actualEndDatetime\": \"2017-05-11T11:30:00.000\","
		        + " \"status\": \"Completed\", \"notes\": \"need more assistants\""
		        + ", \"surgicalAppointmentAttributes\": [{\"value\": \"Surgery on left leg\", \"surgicalAppointmentAttributeType\": {\"id\": 1}}]"
		        + "}";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		SimpleObject surgicalAppointment = deserialize(handle(newPostRequest(getURI() + "/" + getUuid(), post)));
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
		
		assertNotNull(surgicalAppointment);
		assertNotNull(surgicalAppointment.get("id"));
		assertEquals("1", surgicalAppointment.get("id").toString());
		assertEquals("5580cddd-1111-66c8-8d3a-96dc33d109f1", surgicalAppointment.get("uuid"));
		assertEquals(simpleDateFormat.parse("2017-05-11T10:20:00.000"),
		    simpleDateFormat.parse(surgicalAppointment.get("actualStartDatetime")));
		assertEquals(simpleDateFormat.parse("2017-05-11T11:30:00.000"),
		    simpleDateFormat.parse(surgicalAppointment.get("actualEndDatetime")));
		assertEquals("Completed", surgicalAppointment.get("status"));
		assertEquals("need more assistants", surgicalAppointment.get("notes"));
		
		java.util.List surgicalAppointmentAttributes = surgicalAppointment.get("surgicalAppointmentAttributes");
		LinkedHashMap<String, Object> surgicalAppointmentAttribute = (LinkedHashMap<String, Object>) surgicalAppointmentAttributes
		        .get(0);
		assertNotNull(surgicalAppointmentAttribute.get("id"));
		assertEquals("Surgery on left leg", surgicalAppointmentAttribute.get("value"));
	}
	
	@Test
	public void shouldUpdateTheSurgicalAppointmentWithTheAttributes() throws Exception {
		String json = "{\"id\": \"1\", \"uuid\": \"5580cddd-1111-66c8-8d3a-96dc33d109f1\", \"patient\": {\"id\": 1}, "
		        + "\"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"}, "
		        + "\"actualStartDatetime\": \"2017-05-11T10:20:00.000\", \"actualEndDatetime\": \"2017-05-11T11:30:00.000\","
		        + " \"status\": \"Scheduled\", \"notes\": \"need more assistants\""
		        + ", \"surgicalAppointmentAttributes\": [{\"id\": 1, \"uuid\": \"5580cddd-1111-66c8-8d3a-96dc33d10000\", \"value\": \"Surgery on left leg\", \"surgicalAppointmentAttributeType\": {\"id\": 1}}]"
		        + "}";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		SimpleObject surgicalAppointment = deserialize(handle(newPostRequest(getURI() + "/" + getUuid(), post)));
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
		
		assertNotNull(surgicalAppointment);
		assertNotNull(surgicalAppointment.get("id"));
		assertEquals("1", surgicalAppointment.get("id").toString());
		assertEquals("5580cddd-1111-66c8-8d3a-96dc33d109f1", surgicalAppointment.get("uuid"));
		assertEquals(simpleDateFormat.parse("2017-05-11T10:20:00.000"),
		    simpleDateFormat.parse(surgicalAppointment.get("actualStartDatetime")));
		assertEquals(simpleDateFormat.parse("2017-05-11T11:30:00.000"),
		    simpleDateFormat.parse(surgicalAppointment.get("actualEndDatetime")));
		assertEquals("Scheduled", surgicalAppointment.get("status"));
		assertEquals("need more assistants", surgicalAppointment.get("notes"));
		
		java.util.List surgicalAppointmentAttributes = surgicalAppointment.get("surgicalAppointmentAttributes");
		LinkedHashMap<String, Object> surgicalAppointmentAttribute = (LinkedHashMap<String, Object>) surgicalAppointmentAttributes
		        .get(0);
		assertNotNull(surgicalAppointmentAttribute.get("id"));
		assertEquals(1, surgicalAppointmentAttribute.get("id"));
		assertEquals("Surgery on left leg", surgicalAppointmentAttribute.get("value"));
	}
	
	@Test
	public void shouldIgnoreOrderFieldWhenPostedInAppointmentPayload() throws Exception {
		String json = "{\"id\": \"1\", \"uuid\": \"5580cddd-1111-66c8-8d3a-96dc33d109f1\", \"patient\": {\"id\": 1},"
		        + " \"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"},"
		        + " \"status\": \"Scheduled\", \"order\": {\"uuid\": \"dfca4077-493c-496b-8312-856ee5d1cc26\"}}";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		SimpleObject surgicalAppointment = deserialize(handle(newPostRequest(getURI() + "/" + getUuid(), post)));
		
		assertNotNull(surgicalAppointment);
		assertEquals("1", surgicalAppointment.get("id").toString());
		assertEquals(null, surgicalAppointment.get("order"));
	}
	
	@Test
	public void shouldGetBedNumberAndBedLocationAsNullForPatientHavingNoBedAssignment() throws Exception {
		MockHttpServletRequest request = request(RequestMethod.GET, getURI() + "/" + "5580cddd-1111-66c8-8d3a-96dc33d112f2");
		request.setParameter("v", "full");
		SimpleObject surgicalAppointment = deserialize(handle(request));
		
		assertNotNull(surgicalAppointment);
		LinkedHashMap<String, Object> surgicalAppointmentValues = (LinkedHashMap<String, Object>) surgicalAppointment;
		assertEquals("123", surgicalAppointmentValues.get("bedNumber"));
		assertEquals("Ward", surgicalAppointmentValues.get("bedLocation"));
	}
	
	@Test
	public void shouldFindThePatientsAppointmentsWithTheirBlocks() throws Exception {
		MockHttpServletRequest request = request(RequestMethod.GET, getURI());
		request.setParameter("patient", "2b597be0-83c7-4f1d-b3d2-1d61ab128762");
		request.setParameter("v", "custom:(uuid,status,surgicalBlock:(uuid,startDatetime))");
		List<Object> results = (List<Object>) deserialize(handle(request)).get("results");
		
		assertEquals(1, results.size());
		LinkedHashMap<String, Object> appointment = (LinkedHashMap<String, Object>) results.get(0);
		assertEquals("5580cddd-1111-66c8-8d3a-96dc33d109f1", appointment.get("uuid"));
		assertEquals("5580cddd-c290-66c8-8d3a-96dc33d109f1",
		    ((LinkedHashMap<String, Object>) appointment.get("surgicalBlock")).get("uuid"));
	}
	
	@Test
	public void shouldFindOnlyTheAppointmentsInBlocksStartingInTheRange() throws Exception {
		MockHttpServletRequest request = request(RequestMethod.GET, getURI());
		request.setParameter("patient", "2b597be0-83c7-4f1d-b3d2-1d61ab128762");
		request.setParameter("startDatetime", "2017-06-01T00:00:00.000");
		request.setParameter("endDatetime", "2017-06-30T23:59:59.000");
		assertEquals(0, ((List<Object>) deserialize(handle(request)).get("results")).size());
	}
	
	@Test
	public void shouldFindNothingForAnUnknownPatient() throws Exception {
		MockHttpServletRequest request = request(RequestMethod.GET, getURI());
		request.setParameter("patient", "no-such-patient");
		assertEquals(0, ((List<Object>) deserialize(handle(request)).get("results")).size());
	}
	
	@Test
	public void shouldRefuseAStatusThatIsNotAllowed() throws Exception {
		String json = "{\"patient\": {\"id\": 1}, \"surgicalBlock\": { \"id\": 1, \"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"},"
		        + " \"status\": \"DONE\", \"sortWeight\": 0}";
		SimpleObject post = new ObjectMapper().readValue(json, SimpleObject.class);
		exception.expect(org.openmrs.module.operationtheater.exception.ValidationException.class);
		exception.expectMessage("Status DONE is not allowed");
		handle(newPostRequest(getURI(), post));
	}
	
	@Test
	public void shouldShowTheChangeHistoryOnRequest() throws Exception {
		SimpleObject post = new ObjectMapper().readValue("{\"status\": \"POSTPONED\"}", SimpleObject.class);
		handle(newPostRequest(getURI() + "/" + getUuid(), post));
		
		MockHttpServletRequest request = request(RequestMethod.GET, getURI() + "/" + getUuid());
		request.setParameter("v", "custom:(uuid,history)");
		List<Object> history = (List<Object>) deserialize(handle(request)).get("history");
		
		assertEquals(1, history.size());
		LinkedHashMap<String, Object> entry = (LinkedHashMap<String, Object>) history.get(0);
		assertEquals("STATUS_CHANGED", entry.get("action"));
		assertEquals("status: Completed -> POSTPONED", entry.get("changes"));
		assertNotNull(entry.get("user"));
		assertNotNull(entry.get("date"));
	}
	
	private SimpleObject postRequestWithoutBlock(String status) throws Exception {
		String json = "{\"patient\": {\"id\": 2}, \"status\": \"" + status + "\", \"notes\": \"needs ICU after\""
		        + ", \"surgicalAppointmentAttributes\": [{\"value\": \"Thyroidectomy\", \"surgicalAppointmentAttributeType\": {\"id\": 1}}] }";
		return deserialize(handle(newPostRequest(getURI(), new ObjectMapper().readValue(json, SimpleObject.class))));
	}
	
	private List<Object> waitingList() throws Exception {
		MockHttpServletRequest request = request(RequestMethod.GET, getURI());
		request.setParameter("waitingList", "true");
		request.setParameter("v", "custom:(uuid,status,dateCreated,patient:(uuid),surgicalBlock:(uuid))");
		return (List<Object>) deserialize(handle(request)).get("results");
	}
	
	@Test
	public void shouldSaveARequestWithoutABlockAndListItAsWaiting() throws Exception {
		SimpleObject request = postRequestWithoutBlock("REQUESTED");
		assertEquals("REQUESTED", request.get("status"));
		
		List<Object> waiting = waitingList();
		assertEquals(1, waiting.size());
		LinkedHashMap<String, Object> entry = (LinkedHashMap<String, Object>) waiting.get(0);
		assertEquals(request.get("uuid"), entry.get("uuid"));
		assertNotNull(entry.get("dateCreated"));
		assertEquals(null, entry.get("surgicalBlock"));
	}
	
	@Test
	public void shouldRefuseAScheduledAppointmentWithoutABlock() throws Exception {
		exception.expect(org.openmrs.module.operationtheater.exception.ValidationException.class);
		exception.expectMessage("must be REQUESTED or CANCELLED");
		postRequestWithoutBlock("SCHEDULED");
	}
	
	@Test
	public void shouldTakeARequestOffTheWaitingListWhenPlacedInABlock() throws Exception {
		String uuid = (String) postRequestWithoutBlock("REQUESTED").get("uuid");
		String json = "{\"surgicalBlock\": {\"uuid\": \"5580cddd-c290-66c8-8d3a-96dc33d109f1\"}, \"status\": \"SCHEDULED\", \"sortWeight\": 3}";
		handle(newPostRequest(getURI() + "/" + uuid, new ObjectMapper().readValue(json, SimpleObject.class)));
		
		assertEquals(0, waitingList().size());
		MockHttpServletRequest request = request(RequestMethod.GET, getURI() + "/" + uuid);
		request.setParameter("v", "custom:(uuid,history)");
		List<Object> history = (List<Object>) deserialize(handle(request)).get("history");
		LinkedHashMap<String, Object> placed = (LinkedHashMap<String, Object>) history.get(history.size() - 1);
		assertEquals("STATUS_CHANGED", placed.get("action"));
		assertEquals(true,
		    ((String) placed.get("changes")).contains("surgicalBlock: - -> 5580cddd-c290-66c8-8d3a-96dc33d109f1"));
	}
	
	@Test
	public void shouldDropACancelledRequestFromTheWaitingList() throws Exception {
		String uuid = (String) postRequestWithoutBlock("REQUESTED").get("uuid");
		handle(newPostRequest(getURI() + "/" + uuid,
		    new ObjectMapper().readValue("{\"status\": \"CANCELLED\"}", SimpleObject.class)));
		assertEquals(0, waitingList().size());
	}
}
