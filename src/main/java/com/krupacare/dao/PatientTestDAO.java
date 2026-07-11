package com.krupacare.dao;

import com.krupacare.model.PatientTest;
import java.util.List;

public interface PatientTestDAO {
    int addPatientTest(PatientTest pt);
    List<PatientTest> getTestsByPatient(int patientId);
    List<PatientTest> getTestsByBill(int billId);
    boolean updateResult(int ptId, String result, String reportPath, String status);
}
