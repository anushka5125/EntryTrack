package com.agl.vms.repository;

import com.agl.vms.entity.Visitor;
import com.agl.vms.payload.VisitorProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    final String UPDATE_VISITOR_ACCEPTANCE = "UPDATE visitor_details SET visit_acceptance = 'ACCEPTED' WHERE visitor_details_id = :id";

    @Modifying
    @Query(value = UPDATE_VISITOR_ACCEPTANCE, nativeQuery = true)
    public void updateVisitorAcceptance(@Param("id") Long id);

    final String FETCH_VISIT_STATUS = "SELECT v.visit_acceptance FROM visitor_details v WHERE v.visitor_details_id = :visitor_id";

    @Query(value = FETCH_VISIT_STATUS, nativeQuery = true)
    public String fetchVisitStatus(@Param("visitor_id") Long visitorId);

    final String UPDATE_VISITOR_REJECTION = "UPDATE visitor_details SET visit_acceptance = 'REJECTED' WHERE visitor_details_id = :id";

    @Modifying
    @Query(value = UPDATE_VISITOR_REJECTION, nativeQuery = true)
    public void updateVisitorRejection(@Param("id") Long id);

    @Query(value = "SELECT v.contact_no AS contact, v.visitor_time AS timeOfVisit, "
            + "v.visit_acceptance AS acceptance, " + "CONCAT(e.firstName, ' ', e.lastName) AS personName, "
            + "v.visitor_name AS visitorName " + "FROM visitor_details v "
            + "JOIN Employee e ON v.whom_to_meet = e.employeeId "
            + "WHERE DATE(v.visitor_time) BETWEEN :startDate AND :endDate", nativeQuery = true)
    List<Object[]> findAllVisitors(@Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);


    final String FETCH_VISITOR_FOR_EMAIL_NOTIFICATION = "SELECT vd.visitor_details_id, vd.visitor_name, vd.contact_no, vd.visitor_email, vd.visitor_time, vd.purpose_of_visit, CONCAT( CONCAT( UPPER(SUBSTRING(emp.firstName, 1, 1)), LOWER(SUBSTRING(emp.firstName, 2)) ), ' ', CONCAT( UPPER(SUBSTRING(emp.lastName, 1, 1)), LOWER(SUBSTRING(emp.lastName, 2)) ) ) AS employeeName, emp.officialEmail, vd.visitor_details_id, vd.image_path FROM visitor_details vd JOIN Employee emp ON vd.whom_to_meet = emp.employeeId WHERE visitor_details_id = :id";

    @Query(value = FETCH_VISITOR_FOR_EMAIL_NOTIFICATION, nativeQuery = true)
    public List<Object[]> fetchVisitorForEmailNotification(@Param("id") Long id);

//    final String FETCH_ALL_VISITORS = "SELECT vd.visitor_details_id, vd.visitor_name, vd.contact_no, vd.visitor_email, vd.visitor_time, vd.whom_to_meet, vd.purpose_of_visit, vd.visit_acceptance, emp.employeeId, CONCAT( CONCAT( UPPER(SUBSTRING(emp.firstName, 1, 1)), LOWER(SUBSTRING(emp.firstName, 2)) ), ' ', CONCAT( UPPER(SUBSTRING(emp.lastName, 1, 1)), LOWER(SUBSTRING(emp.lastName, 2)) ) ) AS employeeName, emp.employeeCode, d.designationName, vd.image_path FROM visitor_details vd JOIN Employee emp ON vd.whom_to_meet = emp.employeeId JOIN Designation d ON emp.designationId = d.designationId ORDER BY vd.visitor_details_id DESC";
    final String FETCH_ALL_VISITORS = "SELECT vd.visitor_details_id, vd.visitor_name, vd.contact_no, vd.visitor_email, vd.visitor_time, vd.whom_to_meet, vd.purpose_of_visit, vd.visit_acceptance, emp.employee_id, CONCAT( CONCAT( UPPER(SUBSTRING(emp.first_name, 1, 1)), LOWER(SUBSTRING(emp.first_name, 2)) ), ' ', CONCAT( UPPER(SUBSTRING(emp.last_name, 1, 1)), LOWER(SUBSTRING(emp.last_name, 2)) ) ) AS employeeName, emp.employee_code, d.designationName, vd.image_path FROM visitor_details vd JOIN vmsemployee emp ON vd.whom_to_meet = emp.employee_id JOIN Designation d ON emp.designation_id = d.designationId ORDER BY vd.visitor_details_id DESC";

    @Query(value = FETCH_ALL_VISITORS, nativeQuery = true)
    public List<Object[]> fetchVisitors();
    final String FETCH_VISITOR_BY_CONTACT_NUMBER =
            "SELECT vd.visitor_details_id AS visitorDetailsId, " +
                    "vd.visitor_name AS visitorName, " +
                    "vd.contact_no AS visitorContact, " +
                    "vd.visitor_email AS visitorEmail, " +
                    "vd.image_path AS imagePath " +
                    "FROM visitor_details vd WHERE vd.contact_no = :contact_no LIMIT 1";

    @Query(value = FETCH_VISITOR_BY_CONTACT_NUMBER, nativeQuery = true)
    VisitorProjection fetchVisitorByContactNumber(@Param("contact_no") String contactNumber);
//    final String FETCH_VISITOR_BY_ID = "SELECT vd.visitor_details_id, vd.visitor_name, vd.contact_no, vd.visitor_email, vd.visitor_time, vd.whom_to_meet, vd.purpose_of_visit, vd.visit_acceptance, emp.employeeId, CONCAT( CONCAT( UPPER(SUBSTRING(emp.firstName, 1, 1)), LOWER(SUBSTRING(emp.firstName, 2)) ), ' ', CONCAT( UPPER(SUBSTRING(emp.lastName, 1, 1)), LOWER(SUBSTRING(emp.lastName, 2)))) AS employeeName, emp.employeeCode, d.designationName, vd.image_path FROM visitor_details vd JOIN Employee emp ON vd.whom_to_meet = emp.employeeId JOIN Designation d ON emp.designationId = d.designationId WHERE vd.visitor_details_id = :id";
    final String FETCH_VISITOR_BY_ID = "SELECT vd.visitor_details_id, vd.visitor_name, vd.contact_no, vd.visitor_email, vd.visitor_time, vd.whom_to_meet, vd.purpose_of_visit, vd.visit_acceptance, emp.employee_id, CONCAT( CONCAT( UPPER(SUBSTRING(emp.first_name, 1, 1)), LOWER(SUBSTRING(emp.first_name, 2)) ), ' ', CONCAT( UPPER(SUBSTRING(emp.last_name, 1, 1)), LOWER(SUBSTRING(emp.last_name, 2)) ) ) AS employeeName, emp.employee_code, d.designationName, vd.image_path FROM visitor_details vd JOIN vmsemployee emp ON vd.whom_to_meet = emp.employee_id JOIN Designation d ON emp.designation_id = d.designationId WHERE vd.visitor_details_id = :id";

    @Query(value = FETCH_VISITOR_BY_ID, nativeQuery = true)
    public List<Object[]> fetchVisitorById(@Param("id") Long id);

    final String FETCH_DEPARTMENTS = "SELECT dept.departmentId, dept.departmentName FROM Department dept WHERE dept.activeStatus = 'AC' ORDER BY dept.departmentId ASC";

    @Query(value = FETCH_DEPARTMENTS, nativeQuery = true)
    public List<Object[]> fetchDepartments();
    
    final String FETCH_DESIGNATIONS = "SELECT * FROM Designation desi WHERE desi.companyId = 1 AND desi.activeStatus = 'AC' ORDER BY desi.designationName";

    @Query(value = FETCH_DESIGNATIONS, nativeQuery = true)
    public List<Object[]> fetchDesignations();

    final String FETCH_EMPLOYEES_BY_DEPARTMENTS = "SELECT emp.employeeId, emp.employeeCode, CONCAT(UPPER(SUBSTRING(emp.firstName, 1, 1)), LOWER(SUBSTRING(emp.firstName, 2))) AS firstName, CONCAT(UPPER(SUBSTRING(emp.lastName, 1, 1)), LOWER(SUBSTRING(emp.lastName, 2))) AS lastName, emp.officialEmail, dept.departmentId, dept.departmentName, desg.designationId, desg.designationName, emp.activeStatus FROM Employee emp JOIN Department dept on dept.departmentId = emp.departmentId JOIN Designation desg ON desg.designationId = emp.designationId WHERE dept.departmentId IN (:departmentIds) AND emp.activeStatus = 'AC' ORDER BY emp.employeeId DESC";

    @Query(value = FETCH_EMPLOYEES_BY_DEPARTMENTS, nativeQuery = true)
    public List<Object[]> fetchEmployeesByDepartments(@Param("departmentIds") List<Integer> departmentIds);
    
    
    final String FETCH_VMS_EMPLOYEES_BY_DEPARTMENTS = "SELECT emp.employee_id, emp.employee_code, CONCAT( UPPER(SUBSTRING(emp.first_name, 1, 1)), LOWER(SUBSTRING(emp.first_name, 2)) ) AS firstName, CONCAT( UPPER(SUBSTRING(emp.last_name, 1, 1)), LOWER(SUBSTRING(emp.last_name, 2)) ) AS lastName, emp.official_email, dept.departmentId, dept.departmentName, desg.designationId, desg.designationName, emp.active_status, emp.contact_no, emp.reproting_to_employee FROM vmsemployee emp JOIN Department dept ON dept.departmentId = emp.department_id JOIN Designation desg ON desg.designationId = emp.designation_id WHERE dept.departmentId IN(:departmentIds) AND emp.active_status = 'AC' ORDER BY emp.first_name DESC";

    @Query(value = FETCH_VMS_EMPLOYEES_BY_DEPARTMENTS, nativeQuery = true)
    public List<Object[]> fetchVmsEmployeesByDepartments(@Param("departmentIds") List<Integer> departmentIds);

    public static final String FETCH_EMPLOYEES = "SELECT emp.employeeId, emp.employeeCode, CONCAT(UPPER(SUBSTRING(emp.firstName, 1, 1)), LOWER(SUBSTRING(emp.firstName, 2))) AS firstName, CONCAT(UPPER(SUBSTRING(emp.lastName, 1, 1)), LOWER(SUBSTRING(emp.lastName, 2))) AS lastName, emp.officialEmail, dept.departmentId, dept.departmentName, desg.designationId, desg.designationName, emp.activeStatus, emp.contactNo, emp.ReportingToEmployee FROM Employee emp JOIN Department dept ON dept.departmentId = emp.departmentId JOIN Designation desg ON desg.designationId = emp.designationId WHERE emp.companyId = :companyId AND emp.activeStatus = 'AC' ORDER BY emp.employeeId DESC";

    @Query(value = FETCH_EMPLOYEES, nativeQuery = true)
    public List<Object[]> fetchEmployees(@Param("companyId") Long companyId);
    
    public static final String FETCH_VMS_EMPLOYEES = "SELECT emp.employee_id, emp.employee_code, CONCAT( UPPER(SUBSTRING(emp.first_name, 1, 1)), LOWER(SUBSTRING(emp.first_name, 2)) ) AS firstName, CONCAT( UPPER(SUBSTRING(emp.last_name, 1, 1)), LOWER(SUBSTRING(emp.last_name, 2)) ) AS lastName, emp.official_email, dept.departmentId, dept.departmentName, desg.designationId, desg.designationName, emp.active_status, emp.contact_no,emp.reproting_to_employee FROM vmsemployee emp JOIN Department dept ON dept.departmentId = emp.department_id JOIN Designation desg ON desg.designationId = emp.designation_id WHERE emp.active_status = 'AC' ORDER BY emp.employee_id ASC";

    @Query(value = FETCH_VMS_EMPLOYEES, nativeQuery = true)
    public List<Object[]> fetchVmsEmployees();
}
