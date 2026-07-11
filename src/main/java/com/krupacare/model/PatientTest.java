package com.krupacare.model;

import java.sql.Timestamp;

public class PatientTest {
    private int ptId;
    private int patientId;
    private Integer billId;
    private int testId;
    private String testName;   // convenience (joined)
    private double price;      // convenience (joined)
    private Timestamp testDate;
    private String result;
    private String reportPath;
    private String status;

    public PatientTest() {}

    public int getPtId() { return ptId; }
    public void setPtId(int ptId) { this.ptId = ptId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public Integer getBillId() { return billId; }
    public void setBillId(Integer billId) { this.billId = billId; }

    public int getTestId() { return testId; }
    public void setTestId(int testId) { this.testId = testId; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public Timestamp getTestDate() { return testDate; }
    public void setTestDate(Timestamp testDate) { this.testDate = testDate; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getReportPath() { return reportPath; }
    public void setReportPath(String reportPath) { this.reportPath = reportPath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
