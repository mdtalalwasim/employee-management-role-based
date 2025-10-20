package com.mdtalalwasim.ems.service;

import com.mdtalalwasim.ems.dto.EmployeeDto;
import com.mdtalalwasim.ems.entity.Employee;

import java.util.List;

public interface EmployeeService {

    /// without DTOs
//    public Employee createEmployee(Employee employee);
//
//    public Employee getEmployeeById(Long id);
//    public Employee updateEmployee(Long id, Employee employee);
//
//    public List<Employee> getAllEmployees();
//    public void deleteEmployeeById(Long id);


    ///with DTOs
    EmployeeDto createEmployee(EmployeeDto employeeDto);
    EmployeeDto getEmployeeById(Long id);
    EmployeeDto updateEmployee(Long id, EmployeeDto employeeDto);
    List<EmployeeDto> getAllEmployees();
    void deleteEmployeeById(Long id);

}
