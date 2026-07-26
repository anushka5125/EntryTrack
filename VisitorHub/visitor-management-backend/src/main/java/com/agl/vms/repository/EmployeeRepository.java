package com.agl.vms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agl.vms.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
	
}
