package com.krupacare.dao;

import com.krupacare.model.Doctor;
import java.util.List;

public interface DoctorDAO {
    int addDoctor(Doctor doctor);
    List<Doctor> getAllDoctors();
    Doctor getDoctorById(int doctorId);
}
