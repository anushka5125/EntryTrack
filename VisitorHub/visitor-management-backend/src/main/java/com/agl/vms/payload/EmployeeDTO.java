package com.agl.vms.payload;

import java.io.Serializable;

public class EmployeeDTO implements Serializable {
    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private Long employeeId;
    
    private String employeeCode;
    
    private String firstName;
    
    private String lastName;
    
    private String officialEmailId;
    
    private Long departmentId;
    
    private String departmentName;
    
    private Long designationId;
    
    private String designationName;
    
    private String activeStatus;
    
    private String contactNo;
    
    private Long reportingToId;
    
    
    
    
    public Long getReportingToId() {
		return reportingToId;
	}

	public void setReportingToId(Long reportingToId) {
		this.reportingToId = reportingToId;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}

	public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getOfficialEmailId() {
        return officialEmailId;
    }

    public void setOfficialEmailId(String officialEmailId) {
        this.officialEmailId = officialEmailId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Long getDesignationId() {
        return designationId;
    }

    public void setDesignationId(Long designationId) {
        this.designationId = designationId;
    }

    public String getDesignationName() {
        return designationName;
    }

    public void setDesignationName(String designationName) {
        this.designationName = designationName;
    }

    public String getActiveStatus() {
        return activeStatus;
    }

    public void setActiveStatus(String activeStatus) {
        this.activeStatus = activeStatus;
    }

    public EmployeeDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public EmployeeDTO(Long employeeId, String employeeCode, String firstName, String lastName, String officialEmailId,
                       Long departmentId, String departmentName, Long designationId, String designationName, String activeStatus) {
        super();
        this.employeeId = employeeId;
        this.employeeCode = employeeCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.officialEmailId = officialEmailId;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.designationId = designationId;
        this.designationName = designationName;
        this.activeStatus = activeStatus;
    }

    @Override
    public String toString() {
        return "EmployeeDTO [employeeId=" + employeeId + ", employeeCode=" + employeeCode + ", firstName=" + firstName
                + ", lastName=" + lastName + ", officialEmailId=" + officialEmailId + ", departmentId=" + departmentId
                + ", departmentName=" + departmentName + ", designationId=" + designationId + ", designationName="
                + designationName + ", activeStatus=" + activeStatus + "]";
    }

}
