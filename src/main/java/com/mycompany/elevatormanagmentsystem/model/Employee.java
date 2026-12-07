package com.mycompany.elevatormanagmentsystem.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Employee {
    private int employeeId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String city;
    private String street;
    private String ssn;
    private String jobTitle;
    private BigDecimal salary;
    private String phone;
    private String email;
    private LocalDate hireDate;
    private String insurancePolicyNo;
    private String insuranceCompany;
    private Integer supervisorId;

    public Employee() {}

    public Employee(int employeeId, String firstName, String middleName, String lastName,
                    String city, String street, String ssn, String jobTitle, BigDecimal salary,
                    String phone, String email, LocalDate hireDate, String insurancePolicyNo,
                    String insuranceCompany, Integer supervisorId) {
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.city = city;
        this.street = street;
        this.ssn = ssn;
        this.jobTitle = jobTitle;
        this.salary = salary;
        this.phone = phone;
        this.email = email;
        this.hireDate = hireDate;
        this.insurancePolicyNo = insurancePolicyNo;
        this.insuranceCompany = insuranceCompany;
        this.supervisorId = supervisorId;
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public String getInsurancePolicyNo() { return insurancePolicyNo; }
    public void setInsurancePolicyNo(String insurancePolicyNo) { this.insurancePolicyNo = insurancePolicyNo; }

    public String getInsuranceCompany() { return insuranceCompany; }
    public void setInsuranceCompany(String insuranceCompany) { this.insuranceCompany = insuranceCompany; }

    public Integer getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Integer supervisorId) { this.supervisorId = supervisorId; }

    @Override
    public String toString() {
        return employeeId + " - " + firstName + " " + lastName + " (" + jobTitle + ")";
    }
}