package com.krupacare.model;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

public class Bill {
    private int billId;
    private String labNo;
    private int patientId;
    private String patientName;   // convenience (joined)
    private String patientNo;     // convenience (joined)
    private int doctorId;
    private String doctorName;    // convenience (joined)
    private Integer refCenterId;
    private String refCenterName; // convenience (joined)
    private String registrationType;
    private String insuranceProvider;
    private String provisionalDiagnosis;
    private String notes;
    private String remark;
    private boolean emergencyFlag;
    private boolean mlcFlag;
    private String collectionType;
    private Timestamp billDate;
    private Date orderDate;
    private double totalAmount;
    private double amountPaid;
    private String paymentMode;
    private String status;
    private boolean printed;
    private int createdBy;
    private List<BillItem> items;

    public Bill() {}

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public String getLabNo() { return labNo; }
    public void setLabNo(String labNo) { this.labNo = labNo; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getPatientNo() { return patientNo; }
    public void setPatientNo(String patientNo) { this.patientNo = patientNo; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public Integer getRefCenterId() { return refCenterId; }
    public void setRefCenterId(Integer refCenterId) { this.refCenterId = refCenterId; }

    public String getRefCenterName() { return refCenterName; }
    public void setRefCenterName(String refCenterName) { this.refCenterName = refCenterName; }

    public String getRegistrationType() { return registrationType; }
    public void setRegistrationType(String registrationType) { this.registrationType = registrationType; }

    public String getInsuranceProvider() { return insuranceProvider; }
    public void setInsuranceProvider(String insuranceProvider) { this.insuranceProvider = insuranceProvider; }

    public String getProvisionalDiagnosis() { return provisionalDiagnosis; }
    public void setProvisionalDiagnosis(String provisionalDiagnosis) { this.provisionalDiagnosis = provisionalDiagnosis; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public boolean isEmergencyFlag() { return emergencyFlag; }
    public void setEmergencyFlag(boolean emergencyFlag) { this.emergencyFlag = emergencyFlag; }

    public boolean isMlcFlag() { return mlcFlag; }
    public void setMlcFlag(boolean mlcFlag) { this.mlcFlag = mlcFlag; }

    public String getCollectionType() { return collectionType; }
    public void setCollectionType(String collectionType) { this.collectionType = collectionType; }

    public Timestamp getBillDate() { return billDate; }
    public void setBillDate(Timestamp billDate) { this.billDate = billDate; }

    public Date getOrderDate() { return orderDate; }
    public void setOrderDate(Date orderDate) { this.orderDate = orderDate; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public double getDueAmount() { return totalAmount - amountPaid; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isPrinted() { return printed; }
    public void setPrinted(boolean printed) { this.printed = printed; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public List<BillItem> getItems() { return items; }
    public void setItems(List<BillItem> items) { this.items = items; }
}
