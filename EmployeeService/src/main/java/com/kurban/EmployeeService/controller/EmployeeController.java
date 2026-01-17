package com.kurban.EmployeeService.controller;

import com.kurban.EmployeeService.dto.EmployeeDTO;
import com.kurban.EmployeeService.entity.Employee;
import com.kurban.EmployeeService.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/employee")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/all")
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees(){
        List<EmployeeDTO> employees = employeeService.getAllEmployees();
        if(employees.isEmpty()){
            return ResponseEntity.noContent().build();
        }else{
            return ResponseEntity.ok().body(employees);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id){
        Optional<EmployeeDTO> employee = employeeService.getEmployeeById(id);
        if(employee.isEmpty()){
            return ResponseEntity.notFound().build();
        }else{
            return ResponseEntity.ok(employee.get());
        }
    }

    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(@RequestBody Employee employee){
        EmployeeDTO savedEmployee = employeeService.saveEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEmployee);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDTO> updateEmployee(@PathVariable Long id, @RequestBody Employee employee){
        Optional<EmployeeDTO> updatedEmployee = employeeService.updateEmployee(id, employee);
        if(updatedEmployee.isEmpty()){
            return ResponseEntity.notFound().build();
        }else{
            return ResponseEntity.ok(updatedEmployee.get());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployeeById(@PathVariable  Long id){
        if(employeeService.deleteEmployeeById(id)){
            return ResponseEntity.ok("The employee has successfully been deleted.");
        }else{
            return ResponseEntity.notFound().build();
        }
    }
}
