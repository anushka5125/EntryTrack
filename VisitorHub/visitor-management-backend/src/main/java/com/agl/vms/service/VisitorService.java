package com.agl.vms.service;

import com.agl.vms.entity.Employee;
import com.agl.vms.entity.Visitor;
import com.agl.vms.exceptions.GenericException;
import com.agl.vms.exceptions.VisitorNotFoundException;
import com.agl.vms.mapper.EmployeeDtoMapper;
import com.agl.vms.mapper.VisitorMapper;
import com.agl.vms.payload.*;
import com.agl.vms.repository.EmployeeRepository;
import com.agl.vms.repository.VisitorRepository;
import jakarta.mail.MessagingException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VisitorService {
	@Autowired
	private VisitorMapper visitorMapper;
	@Autowired
	private VisitorRepository visitorRepository;
	@Autowired
	private SimpMessagingTemplate messagingTemplate;
	@Autowired
	private EmployeeDtoMapper employeeDtoMapper;

	@Autowired
	private EmailService emailService;
	
	@Autowired
	EmployeeRepository employeeRepository ;
	
	private static final Logger LOGGER = LoggerFactory.getLogger(VisitorService.class);

	public Mono<String> createVisitor(Map<String, String> formFields, MultipartFile visitorImage) {
		try {
			// Step 1: Map form fields to Visitor entity
			Visitor visitor = visitorMapper.formFieldsMapToVisitor(formFields);
			visitor.setAcceptance("PENDING");

			// Step 2: Save the image outside the Tomcat server
			if (visitorImage != null && !visitorImage.isEmpty()) {
				String imagePath = saveImageToFileSystem(visitorImage, visitor.getVisitorEmail());
				visitor.setImagePath(imagePath); // Store the path instead of the image bytes
			}

			// Step 3: Save the visitor and send email notification
			return saveVisitorAndNotify(visitor);

		} catch (IOException e) {
			LOGGER.error("Error processing visitor creation: {}", e.getMessage(), e);
			return Mono.error(new RuntimeException("Error processing visitor creation. Please try again."));
		}
	}

	private String saveImageToFileSystem(MultipartFile visitorImage, String visitorEmail) throws IOException {
		String directoryPath = "/opt/visitor-images/";
		String fileName = "visitor_" + visitorEmail + "_" + System.currentTimeMillis() + ".jpg"; // Unique image name
		Path filePath = Paths.get(directoryPath, fileName);

		// Ensure directory exists
		Files.createDirectories(filePath.getParent());

		// Write image bytes to file
		Files.write(filePath, visitorImage.getBytes());

		LOGGER.info("Image stored at: {}", filePath.toString());
		return filePath.toString(); // Return the image path
	}

	public byte[] getVisitorImage(Long visitorId) {
		try {
			// Fetch visitor details (assuming you have a method to get visitor by ID)
			Visitor visitor = visitorRepository.findById(visitorId)
					.orElseThrow(() -> new RuntimeException("Visitor not found"));

			// Get the path to the image
			String imagePath = visitor.getImagePath();

			if (imagePath == null) {
				throw new RuntimeException("Image not found for visitor ID: " + visitorId);
			}

			// Read image as byte array
			return Files.readAllBytes(Paths.get(imagePath));
		} catch (IOException e) {
			LOGGER.error("Error reading image for visitor ID {}: {}", visitorId, e.getMessage());
			throw new GenericException("Image not found for visitor ID");
		}
	}

	private byte[] convertImageToByteArray(MultipartFile visitorImage) throws IOException {
		if (visitorImage != null && !visitorImage.isEmpty()) {
			return visitorImage.getBytes(); // Convert image to byte array
		}
		return new byte[0]; // Return null if no image is provided
	}

	private Mono<String> saveVisitorAndNotify(Visitor visitor) {
		// Save the visitor using the repository
		return Mono.fromCallable(() -> visitorRepository.save(visitor)) // Wrap blocking operation
				.flatMap(savedVisitor -> {
					// Create visitor confirmation
					VisitorConfirmation visitorConfirmation = visitorMapper.visitorToVisitorConfirmation(savedVisitor,
							savedVisitor.getId());
					// Send updated visitors data to clients
					return sendUpdateVisitorsDataToClient().then(Mono.fromRunnable(() -> {
						try {
							// Call the @Async method, which will run on a separate thread
							emailService.consumeVisitorArrivalNotification(visitorConfirmation);
						} catch (MessagingException e) {
							// Handle exceptions during the email notification
							LOGGER.error("Error sending email notification: {}", e.getMessage(), e);
						}
					}).thenReturn("Visitor created successfully!"));
				}).onErrorResume(error -> {
					LOGGER.error("Error creating visitor: {}", error.getMessage(), error);
					return Mono.error(new RuntimeException("Unable to create visitor. Please try again later."));
				});
	}

	public List<VisitorResponse> fetchVisitors() {
		List<Object[]> visitors = visitorRepository.fetchVisitors();
		return visitors.stream().map(visitorMapper::objectArraytoVisitorResponse).toList();
	}

	public VisitorResponse fetchVisitorByContactNumber(String contactNumber) {
		return Optional.ofNullable(visitorRepository.fetchVisitorByContactNumber(contactNumber))
				.map(visitor -> new VisitorResponse(visitor.getVisitorDetailsId(), visitor.getVisitorName(),
						visitor.getVisitorContact(), visitor.getVisitorEmail(), null, null, null, null, null, null,
						null, visitor.getImagePath()))
				.orElseThrow(() -> {
					String errorMessage = "Visitor not found with contact number " + contactNumber;
					LOGGER.error(errorMessage);
					return new VisitorNotFoundException(errorMessage);
				});
	}

	private Long parseLongSafely(Object value) {
		if (value == null) {
			return null;
		}
		try {
			return Long.parseLong(value.toString());
		} catch (NumberFormatException e) {
			LOGGER.error("Failed to parse Long from value: {}", value);
			return null; // Return null or throw a custom exception if needed
		}
	}

	public Mono<List<EmployeeDTO>> fetchEmployees(Long companyId) {
		List<Object[]> employees = visitorRepository.fetchEmployees(companyId);
		return Mono.just(employeeDtoMapper.toEmployeeDTO(employees));
	}

	@Transactional
	public void updateVisitorAcceptance(Long visitorId) {
		String visitStatus = visitorRepository.fetchVisitStatus(visitorId);

		if ("PENDING".equals(visitStatus)) {
			visitorRepository.updateVisitorAcceptance(visitorId);
			// Fetch the updated visitor and send to WebSocket clients
			fetchVisitorById(visitorId);
			Object[] visitor = visitorRepository.fetchVisitorForEmailNotification(visitorId).get(0);
			VisitorConfirmation visitorConfirmation = visitorMapper.objectArraytoVisitorConfirmation(visitor);
			emailService.consumeVisitConfirmationNotification(visitorConfirmation);

			// Send real-time update via WebSocket
			Mono<VisitorResponse> updatedVisitorResponse = fetchVisitorById(visitorId);
			updatedVisitorResponse.subscribe(visitorResponse -> {
				messagingTemplate.convertAndSend("/topic/notifications", visitorResponse);
			});
		} else {
			throw new GenericException("Visit for visitor already accepted");
		}

	}

	@Transactional
	public void updateVisitorRejection(Long visitorId) {
		String visitStatus = visitorRepository.fetchVisitStatus(visitorId);
		if ("PENDING".equals(visitStatus)) {
			visitorRepository.updateVisitorRejection(visitorId);

			// Fetch the updated visitor and send to WebSocket clients
			fetchVisitorById(visitorId);
			Object[] visitor = visitorRepository.fetchVisitorForEmailNotification(visitorId).get(0);
			VisitorConfirmation visitorConfirmation = visitorMapper.objectArraytoVisitorConfirmation(visitor);
			emailService.consumeVisitRejectionNotification(visitorConfirmation);

			// Send real-time update via WebSocket
			Mono<VisitorResponse> updatedVisitorResponse = fetchVisitorById(visitorId);
			updatedVisitorResponse.subscribe(visitorResponse -> {
				messagingTemplate.convertAndSend("/topic/notifications", visitorResponse);
			});
		} else {
			throw new GenericException("Visit for visitor already rejected");
		}
	}

	public Mono<VisitorResponse> fetchVisitorById(Long id) {
		return Mono.defer(() -> {
			List<Object[]> visitors = visitorRepository.fetchVisitorById(id);
			if (visitors.isEmpty()) {
				LOGGER.info("No visitor found with id: {}", id);
				return Mono.empty(); // Return empty Mono if visitor not found
			}

			Object[] visitor = visitors.get(0);
			VisitorResponse visitorResponse = visitorMapper.objectArraytoVisitorResponse(visitor);

			// Optionally send real-time notification
//            messagingTemplate.convertAndSend("/topic/notifications", visitorResponse);
			return Mono.just(visitorResponse);
		});
	}

	// Method to send updates to WebSocket clients
	private Mono<Void> sendUpdateVisitorsDataToClient() {
		return Mono.fromRunnable(() -> {
			try {
				// Fetch the list of visitors and send updates to WebSocket clients
				List<VisitorResponse> visitorResponses = fetchVisitors();
//                LOGGER.info("Sending updated visitors to Client:: <{}>", visitorResponses);
				messagingTemplate.convertAndSend("/topic/updated-visitors", visitorResponses);
			} catch (Exception e) {
				LOGGER.error("Error sending update to WebSocket clients: {}", e.getMessage(), e);
			}
		});
	}

	public List<DepartmentResponse> fetchDepartments() {
		List<Object[]> departments = visitorRepository.fetchDepartments();
		return departments.stream().map(department -> new DepartmentResponse(Long.parseLong(department[0].toString()),
				department[1].toString())).toList();
	}
	
	public List<DesignationResponse> fetchDesignations() {
		List<Object[]> designations = visitorRepository.fetchDesignations();
		return designations.stream().map(designation -> new DesignationResponse(Long.parseLong(designation[0].toString()),
				designation[1].toString())).toList();
	}


	public List<EmployeeDTO> fetchEmployeesByDepartments(List<Integer> departmentIds) {
		List<Object[]> deptWiseEmployees = visitorRepository.fetchEmployeesByDepartments(departmentIds);
		return employeeDtoMapper.toEmployeeDTO(deptWiseEmployees);
	}
	

	public List<EmployeeDTO> fetchVmsEmployeesByDepartments(List<Integer> departmentIds) {
		List<Object[]> deptWiseEmployees = visitorRepository.fetchVmsEmployeesByDepartments(departmentIds);
		return employeeDtoMapper.toEmployeeDTO(deptWiseEmployees);
	}
	public Map<String, List<VisitorResponse>> fetchVisitorsForCounts() {
		List<Object[]> visitors = visitorRepository.fetchVisitors();
		List<VisitorResponse> visitorResponseList = visitors.stream().map(visitorMapper::objectArraytoVisitorResponse)
				.toList();

		Map<String, List<VisitorResponse>> visitorMap = new HashMap<>();
		visitorMap.put("Today", filterVisitorsByTime(visitorResponseList, "day"));
		visitorMap.put("This Month", filterVisitorsByTime(visitorResponseList, "month"));
		visitorMap.put("This Year", filterVisitorsByTime(visitorResponseList, "year"));
		visitorMap.put("Total Visitors", filterVisitorsByTime(visitorResponseList, "total"));
		return visitorMap;
	}

	private List<VisitorResponse> filterVisitorsByTime(List<VisitorResponse> visitors, String timeUnit) {
		LocalDateTime now = LocalDateTime.now();
		return visitors.stream().filter(visitor -> {
			switch (timeUnit) {
			case "day":
				return visitor.timeOfVisit().toLocalDate().isEqual(now.toLocalDate());
			case "month":
				return visitor.timeOfVisit().getMonthValue() == now.getMonthValue()
						&& visitor.timeOfVisit().getYear() == now.getYear();
			case "year":
				return visitor.timeOfVisit().getYear() == now.getYear();
			case "total":
				return true;
			default:
				return false;
			}
		}).toList();
	}

	public void generateVisitorReport(HttpServletRequest request, HttpServletResponse response, String fromDate,
			String toDate) {

		LocalDate startDate = LocalDate.parse(fromDate);
		LocalDate endDate = LocalDate.parse(toDate);
		String[] columns = { "S. No", "Visitor Name", "Phone", "Person to meet", "Date of visit", "Time of Visit",
				"Status" };
		List<Object[]> results = visitorRepository.findAllVisitors(startDate, endDate);
		List<VisitorResponse> visitors = results.stream()
				.map(row -> new VisitorResponse(null, (String) row[4], (String) row[0], null,
						((Timestamp) row[1]).toLocalDateTime(), null, (String) row[3], null, null, null,
						(String) row[2], null))
				.collect(Collectors.toList());
		try {
			response.setHeader("Content-Disposition", "attachment;filename=visitor_report.xlsx");
			response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, HttpHeaders.CONTENT_DISPOSITION);
			Workbook workbook = ExcelWriter.generateReport(visitors, columns, startDate, endDate);
			ServletOutputStream fileOut = response.getOutputStream();
			workbook.write(fileOut);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}	
	public void saveVmsEmployee(Employee employee) {
	    if (employee.getEmployeeId() != null) {
	        // Updating existing employee
	        Optional<Employee> existingEmployeeOpt = employeeRepository.findById(employee.getEmployeeId());
	        if (existingEmployeeOpt.isPresent()) {
	            Employee existingEmployee = existingEmployeeOpt.get();

	            // Preserve dateCreated and override other fields
	            employee.setDateCreated(existingEmployee.getDateCreated());
	            employee.setDateUpdate(null);
	        } else {
	            // In case the ID is given but not found in DB
	            employee.setDateCreated(new Date());
	        }
	    } else {
	        // Creating new employee
	        employee.setDateCreated(new Date());
	    }

	    employee.setActiveStatus("AC");
	    employeeRepository.save(employee);
	}

	
	public void saveVmsEmployeeFromEmployee() {
		long companyId = 1L;
		List<Object[]> employees = visitorRepository.fetchEmployees(companyId);
		
		List<EmployeeDTO> employeeDTOs = employeeDtoMapper.toEmployeeDTO(employees);
		
		List<Employee> employeeEntities = employeeDtoMapper.toEntityList(employeeDTOs); 
		
		employeeRepository.saveAll(employeeEntities);
	}
	
	public Mono<List<EmployeeDTO>> fetchVmsEmployees(Long companyId) {
		List<Object[]> employees = visitorRepository.fetchVmsEmployees();
		return Mono.just(employeeDtoMapper.toEmployeeDTO(employees));
	}
	
	// public boolean deleteVmsEmployeesById(Long employeeId) {
	//     if (employeeRepository.existsById(employeeId)) {
	//         employeeRepository.deleteById(employeeId);
	//         LOGGER.info("Deleted employee with ID: {}", employeeId);
	//         return true;
	//     } else {
	//     	LOGGER.warn("Attempted to delete non-existent employee ID: {}", employeeId);
	//         return false;
	//     }
	// }

}
