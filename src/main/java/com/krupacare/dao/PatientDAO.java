package com.krupacare.dao;

import com.krupacare.model.Patient;
import java.util.List;

public interface PatientDAO {
    int addPatient(Patient patient);
    List<Patient> getAllPatients();
    Patient getPatientById(int patientId);
    List<Patient> searchPatients(String name, String patientNo, String mobile, String email);
    void assignPatientNo(int patientId, String patientNo);
}
