package com.agl.vms.controller;

import com.agl.vms.entity.Employee;
import com.agl.vms.payload.DepartmentResponse;
import com.agl.vms.payload.DesignationResponse;
import com.agl.vms.payload.EmployeeDTO;
import com.agl.vms.payload.VisitorResponse;
import com.agl.vms.service.VisitorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/visitors")
public class VisitorController {

    @Autowired
    private VisitorService visitorService;

    @Value("${image.directory.path}")
    private String directoryPath;
    private static final String IMAGE_DIRECTORY = "/opt/visitor-images/";

    @PostMapping
    public Mono<ResponseEntity<Map<String, String>>> createVisitor(@RequestParam Map<String, String> formFields,
                                                                   @RequestPart(value = "visitorImage", required = false) MultipartFile visitorImage) {

        // Create the visitor, including handling the image upload
        return visitorService.createVisitor(formFields, visitorImage).map(message -> {
            Map<String, String> response = new HashMap<>();
            response.put("message", message);
            return ResponseEntity.ok(response);
        }).onErrorResume(ex -> {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "An error occurred: " + ex.getMessage());
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse));
        });
    }

    @GetMapping("/image/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        try {
            // Build the file path
            Path imagePath = Paths.get(IMAGE_DIRECTORY).resolve(fileName).normalize();

            // Load the file as a resource
            Resource resource = new UrlResource(imagePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(null);
            }

            // Set the content type for the image (determine type dynamically)
            String contentType = Files.probeContentType(imagePath);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/qr-form/createVisitor")
    public Mono<ResponseEntity<Map<String, String>>> createVisitorForQrForm(@RequestParam Map<String, String> formFields,
                                                                            @RequestPart(value = "visitorImage", required = false) MultipartFile visitorImage) {

        // Create the visitor, including handling the image upload
        return visitorService.createVisitor(formFields, visitorImage).map(message -> {
            Map<String, String> response = new HashMap<>();
            response.put("message", message);
            return ResponseEntity.ok(response);
        }).onErrorResume(ex -> {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "An error occurred: " + ex.getMessage());
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse));
        });
    }

    @GetMapping
    public ResponseEntity<List<VisitorResponse>> fetchVisitors() {
        return ResponseEntity.ok(visitorService.fetchVisitors());
    }

    @GetMapping("/fetchVisitor/{contact-number}")
    public ResponseEntity<VisitorResponse> fetchVisitorByContactNumber(@PathVariable("contact-number") String contactNumber) {
        return ResponseEntity.ok(visitorService.fetchVisitorByContactNumber(contactNumber));
    }

    @GetMapping("/email-fetch/{visitor-id}")
    public Mono<ResponseEntity<VisitorResponse>> fetchVisitorById(@PathVariable("visitor-id") Long visitorId) {
        return visitorService.fetchVisitorById(visitorId).map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

    @GetMapping("/employees")
    public Mono<List<EmployeeDTO>> getExternalData() {
        long companyId = 1L;
        return visitorService.fetchVmsEmployees(companyId);
    }

    @GetMapping("/qr-form/employees")
    public Mono<List<EmployeeDTO>> getEmployees() {
        long companyId = 1L;
        return visitorService.fetchVmsEmployees(companyId);
    }

    @PutMapping("/visit-acceptance/{visitor-details-id}")
    public void updateVisitorAcceptance(@PathVariable("visitor-details-id") Long id) {
        visitorService.updateVisitorAcceptance(id);
    }

    @PutMapping("/visit-rejection/{visitor-details-id}")
    public void updateVisitorRejection(@PathVariable("visitor-details-id") Long id) {
        visitorService.updateVisitorRejection(id);
    }

    @PutMapping("/email-accept/{visitor-details-id}")
    public void acceptVisitViaEmail(@PathVariable("visitor-details-id") Long id) {
        visitorService.updateVisitorAcceptance(id);
    }

    @PutMapping("/email-reject/{visitor-details-id}")
    public void rejectVisitViaEmail(@PathVariable("visitor-details-id") Long id) {
        visitorService.updateVisitorRejection(id);
    }

    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentResponse>> fetchDepartments() {
        return ResponseEntity.ok(visitorService.fetchDepartments());
    }
    
    @GetMapping("/designations")
    public ResponseEntity<List<DesignationResponse>> fetchDesignations() {
        return ResponseEntity.ok(visitorService.fetchDesignations());
    }

    @GetMapping("/qr-form/departments")
    public ResponseEntity<List<DepartmentResponse>> fetchDepartmentsForQrForm() {
        return ResponseEntity.ok(visitorService.fetchDepartments());
    }

    @PostMapping("/employees")
    public ResponseEntity<List<EmployeeDTO>> fetchEmployeesByDepartments(@RequestBody List<Integer> departmentIds) {
        return ResponseEntity.ok(visitorService.fetchEmployeesByDepartments(departmentIds));
    }
    
    @PostMapping("/vmsEmployees")
    public ResponseEntity<List<EmployeeDTO>> fetchVmsEmployeesByDepartments(@RequestBody List<Integer> departmentIds) {
        return ResponseEntity.ok(visitorService.fetchVmsEmployeesByDepartments(departmentIds));
    }

    @PostMapping("/qr-form/employees")
    public ResponseEntity<List<EmployeeDTO>> fetchEmployeesByDepartmentsForQrForm(@RequestBody List<Integer> departmentIds) {
        return ResponseEntity.ok(visitorService.fetchVmsEmployeesByDepartments(departmentIds));
    }

    @GetMapping("/visitorCounts")
    public ResponseEntity<Map<String, List<VisitorResponse>>> fetchVisitorsForCounts() {
        return ResponseEntity.ok(visitorService.fetchVisitorsForCounts());
    }

    @GetMapping(path = "/visitor-report/{fromDate}/{toDate}")
    public void generateVisitorReport(@PathVariable("fromDate") String fromDate, @PathVariable("toDate") String toDate, HttpServletRequest request, HttpServletResponse response) {
        visitorService.generateVisitorReport(request, response, fromDate, toDate);
    }
    
    @PostMapping("/saveEmployee")
    public void saveEmployeeFrom(@RequestBody Employee employee ) {
    	visitorService.saveVmsEmployee(employee);
    }
    
    @PostMapping("/saveVMSEmployeeFromEmployee")
    public void saveVMSEmployeeFromEmployee() {
    	visitorService.saveVmsEmployeeFromEmployee();
    }
    
    @GetMapping("/VmsEmployees")
    public Mono<List<EmployeeDTO>> fetchVmsEmployees() {
        long companyId = 1L;
        return visitorService.fetchVmsEmployees(companyId);
    }
    
    // @DeleteMapping("/vms-employees/{employeeId}")
    // public ResponseEntity<String> deleteVmsEmployeeById(@PathVariable Long employeeId) {
    //     boolean deleted = visitorService.deleteVmsEmployeesById(employeeId);
    //     if (deleted) {
    //         return ResponseEntity.ok("Employee with ID " + employeeId + " has been deleted successfully.");
    //     } else {
    //         return ResponseEntity.status(HttpStatus.NOT_FOUND)
    //                 .body("Employee with ID " + employeeId + " not found.");
    //     }
    // }

}

