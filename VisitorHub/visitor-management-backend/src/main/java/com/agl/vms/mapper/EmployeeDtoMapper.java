package com.agl.vms.mapper;

import com.agl.vms.entity.Employee;
import com.agl.vms.payload.EmployeeDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EmployeeDtoMapper {
    public List<EmployeeDTO> toEmployeeDTO(List<Object[]> employees) {
        List<EmployeeDTO> visitorEmployeeList = new ArrayList<>();

        for (Object[] visitorEmployee : employees) {
            EmployeeDTO employeeDto = createEmployeeDTO(visitorEmployee);
            visitorEmployeeList.add(employeeDto);
        }

        return visitorEmployeeList;
    }

    private EmployeeDTO createEmployeeDTO(Object[] employees) {
        EmployeeDTO employeeDto = new EmployeeDTO();
        employeeDto.setEmployeeId(parseLong(employees[0]));
        employeeDto.setEmployeeCode(getStringValue(employees[1]));
        employeeDto.setFirstName(getStringValue(employees[2]));
        employeeDto.setLastName(getStringValue(employees[3]));
        employeeDto.setOfficialEmailId(getStringValue(employees[4]));
        employeeDto.setDepartmentId(parseLong(employees[5]));
        employeeDto.setDepartmentName(getStringValue(employees[6]));
        employeeDto.setDesignationId(parseLong(employees[7]));
        employeeDto.setDesignationName(getStringValue(employees[8]));
        employeeDto.setActiveStatus(getStringValue(employees[9]));
        employeeDto.setContactNo(getStringValue(employees[10]));
        employeeDto.setReportingToId(parseLong(employees[11]));
        

        return employeeDto;
    }

    private Long parseLong(Object value) {
        return value != null ? Long.parseLong(value.toString()) : null;
    }

    private String getStringValue(Object value) {
        return value != null ? value.toString() : "";
    }
    
    public Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        employee.setEmployeeCode(dto.getEmployeeCode());
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setOfficialEmail(dto.getOfficialEmailId());
        employee.setDepartmentId(dto.getDepartmentId());
        employee.setDesignationId(dto.getDesignationId());
        employee.setContactNo(dto.getContactNo());
        employee.setReprotingToEmployee(dto.getReportingToId());
        employee.setActiveStatus(dto.getActiveStatus());
        employee.setDateCreated(new Date());
        return employee;
    }

    public List<Employee> toEntityList(List<EmployeeDTO> dtos) {
        return dtos.stream()
                   .map(this::toEntity)
                   .collect(Collectors.toList());
    }
}
