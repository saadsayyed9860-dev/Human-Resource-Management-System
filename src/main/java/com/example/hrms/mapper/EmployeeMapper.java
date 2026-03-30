package com.example.hrms.mapper;

import com.example.hrms.dto.EmployeeDTO;
import com.example.hrms.model.Employee;

public class EmployeeMapper {

    public static Employee toEntity(EmployeeDTO dto) {
        Employee emp = new Employee();
        if (dto.getId() != null) emp.setId(dto.getId());
        emp.setName(dto.getName());
        emp.setEmail(dto.getEmail());
        emp.setDepartment(dto.getDepartment());
        emp.setDesignation(dto.getDesignation());
        emp.setSalary(dto.getSalary());
        emp.setContactNo(dto.getContactNo());
        emp.setGender(dto.getGender());
        emp.setAddress(dto.getAddress());
        emp.setVillage(dto.getVillage());
        emp.setState(dto.getState());
        emp.setCountry(dto.getCountry());
        emp.setLandline(dto.getLandline());
        emp.setDateOfBirth(dto.getDateOfBirth());
        emp.setNationality(dto.getNationality());
        emp.setStatus(dto.getStatus());
        return emp;
    }

    public static EmployeeDTO toDTO(Employee emp) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(emp.getId());
        dto.setName(emp.getName());
        dto.setEmail(emp.getEmail());
        dto.setDepartment(emp.getDepartment());
        dto.setDesignation(emp.getDesignation());
        dto.setSalary(emp.getSalary());
        dto.setContactNo(emp.getContactNo());
        dto.setGender(emp.getGender());
        dto.setAddress(emp.getAddress());
        dto.setVillage(emp.getVillage());
        dto.setState(emp.getState());
        dto.setCountry(emp.getCountry());
        dto.setLandline(emp.getLandline());
        dto.setDateOfBirth(emp.getDateOfBirth());
        dto.setNationality(emp.getNationality());
        dto.setStatus(emp.getStatus());
        return dto;
    }
}