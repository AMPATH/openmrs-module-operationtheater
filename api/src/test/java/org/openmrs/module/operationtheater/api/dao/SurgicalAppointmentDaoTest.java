package org.openmrs.module.operationtheater.api.dao;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.openmrs.Location;
import org.openmrs.Patient;
import org.openmrs.Provider;
import org.openmrs.api.context.Context;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointment;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAttribute;
import org.openmrs.module.operationtheater.api.model.SurgicalAppointmentAudit;
import org.openmrs.module.operationtheater.api.model.SurgicalBlock;
import org.openmrs.web.test.BaseModuleWebContextSensitiveTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

@RunWith(SpringJUnit4ClassRunner.class)
@org.springframework.test.context.ContextConfiguration(locations = {
        "classpath:TestingApplicationContext.xml" }, inheritLocations = true)
public class SurgicalAppointmentDaoTest extends BaseModuleWebContextSensitiveTest {
	
	@Autowired
	SurgicalAppointmentDao surgicalAppointmentDao;
	
	private SimpleDateFormat simpleDateFormat;
	
	private SurgicalBlock surgicalBlock;
	
	private SurgicalAppointment surgicalAppointment;
	
	@Before
	public void setUp() throws Exception {
		executeDataSet("surgicalAppointments.xml");
		simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		surgicalBlock = new SurgicalBlock();
		surgicalAppointment = new SurgicalAppointment();
	}
	
	@Test
	public void shouldSaveSurgicalAppointment() throws Exception {
		Date startDatetime = simpleDateFormat.parse("2017-04-24 11:30:00");
		Date endDatetime = simpleDateFormat.parse("2017-04-24 13:00:00");
		Location location = Context.getLocationService().getLocation(1);
		Provider provider = Context.getProviderService().getProvider(1);
		Patient patient = Context.getPatientService().getPatient(1);
		surgicalBlock.setId(1);
		surgicalBlock.setStartDatetime(startDatetime);
		surgicalBlock.setEndDatetime(endDatetime);
		surgicalBlock.setLocation(location);
		surgicalBlock.setProvider(provider);
		
		surgicalAppointment.setSurgicalBlock(surgicalBlock);
		surgicalAppointment.setPatient(patient);
		surgicalAppointment.setStatus("Completed");
		surgicalAppointment.setNotes("need more assistants");
		
		SurgicalAppointment savedSurgicalAppointment = surgicalAppointmentDao.save(surgicalAppointment);
		
		assertNotNull(savedSurgicalAppointment);
		assertEquals(patient, savedSurgicalAppointment.getPatient());
		assertEquals(null, savedSurgicalAppointment.getActualStartDatetime());
		assertEquals(null, savedSurgicalAppointment.getActualEndDatetime());
		assertEquals("Completed", savedSurgicalAppointment.getStatus());
		assertEquals("need more assistants", savedSurgicalAppointment.getNotes());
	}
	
	@Test
	public void shouldReturnTheListOfSurgicalAppointmentsWithOverlappingActualTime() throws ParseException {
		Date startDatetime = simpleDateFormat.parse("2017-06-06 9:00:00");
		Date endDatetime = simpleDateFormat.parse("2017-06-06 10:30:00");
		Location location = Context.getLocationService().getLocation(1);
		Provider provider = Context.getProviderService().getProvider(1);
		Patient patient = Context.getPatientService().getPatient(1);
		surgicalBlock.setId(1);
		surgicalBlock.setStartDatetime(startDatetime);
		surgicalBlock.setEndDatetime(endDatetime);
		surgicalBlock.setLocation(location);
		surgicalBlock.setProvider(provider);
		
		surgicalAppointment.setSurgicalBlock(surgicalBlock);
		surgicalAppointment.setPatient(patient);
		surgicalAppointment.setStatus("Completed");
		surgicalAppointment.setNotes("need more assistants");
		surgicalAppointment.setActualStartDatetime(startDatetime);
		surgicalAppointment.setActualEndDatetime(endDatetime);
		List<SurgicalAppointment> overlappingSurgicalAppointments = surgicalAppointmentDao
		        .getOverlappingActualTimeEntriesForAppointment(surgicalAppointment);
		
		assertEquals(1, overlappingSurgicalAppointments.size());
		assertEquals(simpleDateFormat.parse("2017-06-06 10:00:00.0"),
		    overlappingSurgicalAppointments.get(0).getActualStartDatetime());
		assertEquals(simpleDateFormat.parse("2017-06-06 11:00:00.0"),
		    overlappingSurgicalAppointments.get(0).getActualEndDatetime());
	}
	
	@Test
	public void shouldReturnEmptyListForAppointmentsWithNoActualStartDateAndEndDatetime() {
		SurgicalAppointment surgicalAppointment = new SurgicalAppointment();
		surgicalAppointment.setSurgicalBlock(surgicalBlock);
		List<SurgicalAppointment> overlappingSurgicalAppointments = surgicalAppointmentDao
		        .getOverlappingActualTimeEntriesForAppointment(surgicalAppointment);
		assertEquals(0, overlappingSurgicalAppointments.size());
	}
	
	@Test
	public void shouldNotReturnOverlappingAppointmentsWhichArePostponed() throws ParseException {
		Date startDatetime = simpleDateFormat.parse("2017-06-06 11:00:00");
		Date endDatetime = simpleDateFormat.parse("2017-06-06 12:30:00");
		Location location = Context.getLocationService().getLocation(1);
		Provider provider = Context.getProviderService().getProvider(1);
		Patient patient = Context.getPatientService().getPatient(1);
		surgicalBlock.setId(1);
		surgicalBlock.setStartDatetime(startDatetime);
		surgicalBlock.setEndDatetime(endDatetime);
		surgicalBlock.setLocation(location);
		surgicalBlock.setProvider(provider);
		
		surgicalAppointment.setSurgicalBlock(surgicalBlock);
		surgicalAppointment.setPatient(patient);
		surgicalAppointment.setActualStartDatetime(startDatetime);
		surgicalAppointment.setActualEndDatetime(endDatetime);
		List<SurgicalAppointment> overlappingSurgicalAppointments = surgicalAppointmentDao
		        .getOverlappingActualTimeEntriesForAppointment(surgicalAppointment);
		assertEquals(0, overlappingSurgicalAppointments.size());
	}
	
	@Test
	public void shouldGetSurgicalAppointmentByUuid() throws ParseException {
		String appointmentUuid = "5580cddd-1111-66c8-8d3a-96dc1111111";
		SurgicalAppointment surgicalAppointment = surgicalAppointmentDao.getSurgicalAppointmentByUuid(appointmentUuid);
		assertEquals(surgicalAppointment.getId(), 6, 0);
		assertEquals(surgicalAppointment.getUuid(), appointmentUuid);
		assertEquals(surgicalAppointment.getSurgicalBlock().getId(), 1, 0);
		assertEquals(surgicalAppointment.getPatient().getId(), 1, 0);
		assertEquals(surgicalAppointment.getStatus(), "Completed");
	}
	
	@Test
	public void shouldGetSurgicalAppointmentAttributeByUuid() throws ParseException {
		String attributeUuid = "5580cddd-1111-11232-8d3a-96dc33d1123";
		SurgicalAppointmentAttribute surgicalAppointmentAttribute = surgicalAppointmentDao
		        .getSurgicalAppointmentAttributeByUuid(attributeUuid);
		assertEquals(surgicalAppointmentAttribute.getId(), 2, 0);
		assertEquals(surgicalAppointmentAttribute.getUuid(), attributeUuid);
		assertEquals(surgicalAppointmentAttribute.getSurgicalAppointment().getUuid(), "5580cddd-1111-66c8-8d3a-96dc1111111");
		assertEquals(surgicalAppointmentAttribute.getSurgicalAppointmentAttributeType().getName(), "Procedure");
		assertEquals(surgicalAppointmentAttribute.getValue(), "Surgery on left hand");
	}
	
	@Test
	public void shouldGetThePatientsAppointmentsInBlocksStartingInTheRange() throws Exception {
		Patient patient = Context.getPatientService().getPatient(1);
		
		List<SurgicalAppointment> all = surgicalAppointmentDao.getSurgicalAppointmentsForPatient(patient, null, null);
		assertEquals(6, all.size());
		
		List<SurgicalAppointment> inRange = surgicalAppointmentDao.getSurgicalAppointmentsForPatient(patient,
		    simpleDateFormat.parse("2017-04-24 00:00:00"), simpleDateFormat.parse("2017-04-24 23:59:59"));
		assertEquals(6, inRange.size());
		
		List<SurgicalAppointment> later = surgicalAppointmentDao.getSurgicalAppointmentsForPatient(patient,
		    simpleDateFormat.parse("2017-04-25 00:00:00"), null);
		assertEquals(0, later.size());
	}
	
	@Test
	public void shouldGetNoAppointmentsForAPatientWithoutAny() throws Exception {
		Patient other = Context.getPatientService().getPatient(2);
		assertEquals(0, surgicalAppointmentDao.getSurgicalAppointmentsForPatient(other, null, null).size());
	}
	
	@Test
	public void shouldRecordTheCreationOfAnAppointment() throws Exception {
		SurgicalAppointment appointment = new SurgicalAppointment();
		appointment.setPatient(Context.getPatientService().getPatient(1));
		appointment.setSurgicalBlock(
		    surgicalAppointmentDao.getSurgicalAppointmentByUuid("5580cddd-1111-66c8-8d3a-96dc33d109f1").getSurgicalBlock());
		appointment.setStatus("SCHEDULED");
		surgicalAppointmentDao.save(appointment);
		
		List<SurgicalAppointmentAudit> history = surgicalAppointmentDao.getHistory(appointment);
		assertEquals(1, history.size());
		assertEquals("CREATED", history.get(0).getAction());
		assertEquals("status: SCHEDULED\nsurgicalBlock: 5580cddd-c290-66c8-8d3a-96dc33d109f1", history.get(0).getChanges());
		assertNotNull(history.get(0).getCreator());
	}
	
	@Test
	public void shouldRecordWhatChangedWithTheOldAndNewValues() throws Exception {
		SurgicalAppointment appointment = surgicalAppointmentDao
		        .getSurgicalAppointmentByUuid("5580cddd-1111-66c8-8d3a-96dc33d109f1");
		appointment.setStatus("CANCELLED");
		appointment.setNotes("patient unfit");
		surgicalAppointmentDao.save(appointment);
		
		List<SurgicalAppointmentAudit> history = surgicalAppointmentDao.getHistory(appointment);
		assertEquals(1, history.size());
		assertEquals("CANCELLED", history.get(0).getAction());
		assertEquals("status: Completed -> CANCELLED\nnotes: need more assistants -> patient unfit",
		    history.get(0).getChanges());
	}
	
	@Test
	public void shouldRecordNothingWhenNothingAuditedChanged() throws Exception {
		SurgicalAppointment appointment = surgicalAppointmentDao
		        .getSurgicalAppointmentByUuid("5580cddd-1111-66c8-8d3a-96dc33d109f1");
		surgicalAppointmentDao.save(appointment);
		assertEquals(0, surgicalAppointmentDao.getHistory(appointment).size());
	}
	
	@Test
	public void shouldListOnlyRequestsWithoutABlockAsWaiting() throws Exception {
		assertEquals(0, surgicalAppointmentDao.getWaitingList().size());
		
		SurgicalAppointment request = new SurgicalAppointment();
		request.setPatient(Context.getPatientService().getPatient(2));
		request.setStatus("REQUESTED");
		surgicalAppointmentDao.save(request);
		
		SurgicalAppointment cancelled = new SurgicalAppointment();
		cancelled.setPatient(Context.getPatientService().getPatient(2));
		cancelled.setStatus("CANCELLED");
		surgicalAppointmentDao.save(cancelled);
		
		List<SurgicalAppointment> waiting = surgicalAppointmentDao.getWaitingList();
		assertEquals(1, waiting.size());
		assertEquals(request.getUuid(), waiting.get(0).getUuid());
		assertEquals(1, surgicalAppointmentDao.getHistory(request).size());
	}
}
