package model;

import java.sql.Date;

public class Employee {

    private int employeeId;
    private String employeeName;
    private String gender;
    private String phone;
    private String department;
    private String designation;
    private double salary;
    private String fatherName;
    private String motherName;
    private String maritalStatus;
    private String emergencyContact;
    private String emergencyRelation;
    private int monthlyLeaveLimit;
    private Date joiningDate;
    private Date leavingDate;
    private String employmentStatus;
    private String exitReason;

    // Default Constructor
    public Employee() {
    }

    // Parameterized Constructor
    public Employee(int employeeId,
                    String employeeName,
                    String gender,
                    String phone,
                    String department,
                    String designation,
                    double salary) {

        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.gender = gender;
        this.phone = phone;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
    }

    // Getters & Setters

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getEmergencyRelation() {
        return emergencyRelation;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public String getMotherName() {
        return motherName;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setEmergencyRelation(String emergencyRelation) {
        this.emergencyRelation = emergencyRelation;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public void setMotherName(String motherName) {
        this.motherName = motherName;
    }

    public void setFatherName(String fatherName) {
        this.fatherName = fatherName;
    }

    public int getMonthlyLeaveLimit() {
        return monthlyLeaveLimit;
    }

    public void setMonthlyLeaveLimit(int monthlyLeaveLimit) {
        this.monthlyLeaveLimit = monthlyLeaveLimit;
    }

    public Date getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(Date joiningDate) {
        this.joiningDate = joiningDate;
    }

    public Date getLeavingDate() {
        return leavingDate;
    }

    public void setLeavingDate(Date leavingDate) {
        this.leavingDate = leavingDate;
    }

    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public String getExitReason() {
        return exitReason;
    }

    public void setExitReason(String exitReason) {
        this.exitReason = exitReason;
    }

    @Override
    public String toString() {

        return employeeId + " - " + employeeName;

    }

}