package com.school.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model representing a Student.
 */
public class Student {
    private Long id;
    private String rollNo;
    private String name;
    private Date dob;
    private String gender; // MALE, FEMALE, OTHER
    private String className;
    private String section;
    private String guardianName;
    private String phone;
    private String email;
    private String address;
    private Date admissionDate;
    private Timestamp createdAt;

    public Student() {}

    public Student(String rollNo, String name, Date dob, String gender, String className,
                   String section, String guardianName, String phone, String email,
                   String address, Date admissionDate) {
        this.rollNo = rollNo;
        this.name = name;
        this.dob = dob;
        this.gender = gender;
        this.className = className;
        this.section = section;
        this.guardianName = guardianName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.admissionDate = admissionDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getAdmissionDate() {
        return admissionDate;
    }

    public void setAdmissionDate(Date admissionDate) {
        this.admissionDate = admissionDate;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return rollNo + " - " + name + " (" + className + "-" + section + ")";
    }
}
