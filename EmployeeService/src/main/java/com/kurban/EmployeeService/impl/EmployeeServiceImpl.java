package com.kurban.EmployeeService.impl;

import com.kurban.EmployeeService.client.CompanyClient;
import com.kurban.EmployeeService.dto.EmployeeDTO;
import com.kurban.EmployeeService.entity.Employee;
import com.kurban.EmployeeService.external.Company;
import com.kurban.EmployeeService.repository.EmployeeRepository;
import com.kurban.EmployeeService.service.EmployeeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final CompanyClient companyClient;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,CompanyClient companyClient){
        this.employeeRepository = employeeRepository;
        this.companyClient = companyClient;
    }

    private EmployeeDTO convertEmployeeToDTO(Employee employee){
        Long companyId = employee.getCompanyId();
        Company company = companyClient.getCompanyById(companyId);
        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setId(employee.getId());
        employeeDTO.setName(employee.getName());
        employeeDTO.setTitle(employee.getTitle());
        employeeDTO.setSalary(employee.getSalary());
        employeeDTO.setCompany(company);
        return employeeDTO;
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        return employees.stream().map(this::convertEmployeeToDTO).collect(Collectors.toList());
    }

    @Override
    public Optional<EmployeeDTO> getEmployeeById(Long id) {
        Optional<Employee> employeeOptional = employeeRepository.findById(id);
        if(employeeOptional.isEmpty()){
            return Optional.empty();
        }
        return Optional.of(convertEmployeeToDTO(employeeOptional.get()));
    }

    @Override
    public EmployeeDTO saveEmployee(Employee employee) {
        return convertEmployeeToDTO(employeeRepository.save(employee));
    }

    @Override
    public Optional<EmployeeDTO> updateEmployee(Long id, Employee employee) {
        Optional<Employee> employeeOptional = employeeRepository.findById(id);
        if(employeeOptional.isEmpty()){
            return Optional.empty();
        }

        Employee existingEmployee = employeeOptional.get();
        existingEmployee.setName(employee.getName());
        existingEmployee.setTitle(employee.getTitle());
        existingEmployee.setSalary(employee.getSalary());
        existingEmployee.setCompanyId(employee.getCompanyId());
        return Optional.of(convertEmployeeToDTO(employeeRepository.save(existingEmployee)));
    }

    @Override
    public boolean deleteEmployeeById(Long id) {
        if(employeeRepository.existsById(id)){
            employeeRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
