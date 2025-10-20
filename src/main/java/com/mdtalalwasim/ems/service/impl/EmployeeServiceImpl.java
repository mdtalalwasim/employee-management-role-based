package com.mdtalalwasim.ems.service.impl;

import com.mdtalalwasim.ems.dto.EmployeeDto;
import com.mdtalalwasim.ems.entity.Employee;
import com.mdtalalwasim.ems.exception.ResourceNotFoundException;
import com.mdtalalwasim.ems.repository.EmployeeRepository;
import com.mdtalalwasim.ems.service.EmployeeService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    ///mapToDto
    private EmployeeDto mapToDto(Employee employee){
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(employee.getId());
        employeeDto.setName(employee.getName());
        employeeDto.setEmail(employee.getEmail());
        employeeDto.setDepartment(employee.getDepartment());
        employeeDto.setSalary(employee.getSalary());
        return employeeDto;
    }


    ///mapToEntity
    private Employee mapToEntity(EmployeeDto employeeDto){
        Employee employee = new Employee();
        employee.setId(employeeDto.getId());
        employee.setName(employeeDto.getName());
        employee.setEmail(employeeDto.getEmail());
        employee.setDepartment(employeeDto.getDepartment());
        employee.setSalary(employeeDto.getSalary());
        return employee;
    }




//    @Override
//    public EmployeeDto createEmployee(EmployeeDto employeeDto) {
//        Employee employee = mapToEntity(employeeDto);
//        Employee savedEmployee = employeeRepository.save(employee);
//        return mapToDto(savedEmployee);
//    }

    //updated with Role
    //Integrate security into Employee flow (owner checks)
    @Override
    public EmployeeDto createEmployee(EmployeeDto employeeDto) {
        Employee employee = mapToEntity(employeeDto);

        // set createdBy from security context (if authenticated)
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails) {
            employee.setCreatedBy(((UserDetails) auth.getPrincipal()).getUsername());
        }

        Employee savedEmployee = employeeRepository.save(employee);
        return mapToDto(savedEmployee);
    }

    //getEmployeeById — enforce owner or admin
    @Override
    public EmployeeDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found for this id :: " + id));

        var auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        String currentUser = auth.getName();


        if (!isAdmin && !currentUser.equals(employee.getCreatedBy())) {
            throw new AccessDeniedException("Not allowed to access this resource");
        }

        return mapToDto(employee);
    }

    //before auth implementation
//    @Override
//    public EmployeeDto getEmployeeById(Long id) {
//        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found for this id :: " + id));
//        return mapToDto(employee);
//    }

    @Override
    public EmployeeDto updateEmployee(Long id, EmployeeDto employeeDto) {
        Employee existingEmployee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found for this id :: " + id));
        existingEmployee.setName(employeeDto.getName());
        existingEmployee.setEmail(employeeDto.getEmail());
        existingEmployee.setDepartment(employeeDto.getDepartment());
        existingEmployee.setSalary(employeeDto.getSalary());
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return mapToDto(updatedEmployee);
    }

    @Override
    public List<EmployeeDto> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public void deleteEmployeeById(Long id) {
        /// this one
        //EmployeeDto existingEmployee = getEmployeeById(id);
        //employeeRepository.delete(mapToEntity(existingEmployee));

        ///OR
        //employeeRepository.findById(id).ifPresent(employeeRepository::delete);
        ///OR
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found for this id :: " + id));
        employeeRepository.delete(employee);

    }


    /// without DTOs
//    @Override
//    public Employee createEmployee(Employee employee) {
//        return employeeRepository.save(employee);
//    }
//
//    @Override
//    public Employee getEmployeeById(Long id) {
//        return employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found for this id :: " + id));
//    }
//
//    @Override
//    public Employee updateEmployee(Long id, Employee employee) {
//        Employee existingEmployee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found for this id :: " + id));
//        existingEmployee.setName(employee.getName());
//        existingEmployee.setEmail(employee.getEmail());
//        existingEmployee.setDepartment(employee.getDepartment());
//        existingEmployee.setSalary(employee.getSalary());
//        return employeeRepository.save(existingEmployee);
//
//    }
//
//    @Override
//    public List<Employee> getAllEmployees() {
//        return employeeRepository.findAll();
//    }
//
//    @Override
//    public void deleteEmployeeById(Long id) {
//        Employee existingEmployee = getEmployeeById(id);
//        employeeRepository.delete(existingEmployee);
//
//    }
}
