package com.school.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model representing a Faculty/Teacher member.
 */
public class Faculty {
    private Long id;
    private String empCode;
    private String name;
    private String subject;
    private String qualification;
    private String phone;
    private String email;
    private Date joiningDate;
    private BigDecimal salary;
    private Timestamp createdAt;

    public Faculty() {}

    public Faculty(String empCode, String name, String subject, String qualification,
                   String phone, String email, Date joiningDate, BigDecimal salary) {
        this.empCode = empCode;
        this.name = name;
        this.subject = subject;
        this.qualification = qualification;
        this.phone = phone;
        this.email = email;
        this.joiningDate = joiningDate;
        this.salary = salary;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmpCode() {
        return empCode;
    }

    public void setEmpCode(String empCode) {
        this.empCode = empCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getQualification() {
        return qualification;
    }

    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(Date joiningDate) {
        this.joiningDate = joiningDate;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return empCode + " - " + name + " (" + subject + ")";
    }
}
