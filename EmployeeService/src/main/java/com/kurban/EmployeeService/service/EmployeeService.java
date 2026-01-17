package com.kurban.EmployeeService.service;

import com.kurban.EmployeeService.dto.EmployeeDTO;
import com.kurban.EmployeeService.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {
    List<EmployeeDTO> getAllEmployees();
    Optional<EmployeeDTO> getEmployeeById(Long id);
    EmployeeDTO saveEmployee(Employee employee);
    Optional<EmployeeDTO> updateEmployee(Long id, Employee employee);
    boolean deleteEmployeeById(Long id);
}
