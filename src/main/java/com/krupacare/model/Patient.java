package com.krupacare.model;

import java.sql.Timestamp;

public class Patient {
    private int patientId;
    private String patientNo;
    private String initial;
    private String name;
    private int ageYears;
    private int ageMonths;
    private int ageDays;
    private String sex;
    private String mobile;
    private String email;
    private String address;
    private int doctorId;
    private String doctorName;   // convenience field (joined from doctors table)
    private int createdBy;
    private Timestamp createdAt;

    public Patient() {}

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }

    public String getInitial() { return initial; }
    public void setInitial(String initial) { this.initial = initial; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAgeYears() { return ageYears; }
    public void setAgeYears(int ageYears) { this.ageYears = ageYears; }

    public int getAgeMonths() { return ageMonths; }
    public void setAgeMonths(int ageMonths) { this.ageMonths = ageMonths; }

    public int getAgeDays() { return ageDays; }
    public void setAgeDays(int ageDays) { this.ageDays = ageDays; }

    public String getAgeDisplay() {
        StringBuilder sb = new StringBuilder();
        if (ageYears > 0) sb.append(ageYears).append(" Yrs ");
        if (ageMonths > 0) sb.append(ageMonths).append(" Mo ");
        if (ageDays > 0 && ageYears == 0) sb.append(ageDays).append(" Days");
        if (sb.length() == 0) sb.append("0 Yrs");
        return sb.toString().trim();
    }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
