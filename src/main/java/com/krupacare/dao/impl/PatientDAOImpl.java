package com.krupacare.dao.impl;

import com.krupacare.dao.PatientDAO;
import com.krupacare.model.Patient;
import com.krupacare.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAOImpl implements PatientDAO {

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setPatientId(rs.getInt("patient_id"));
        p.setPatientNo(rs.getString("patient_no"));
        p.setInitial(rs.getString("initial"));
        p.setName(rs.getString("name"));
        p.setAgeYears(rs.getInt("age_years"));
        p.setAgeMonths(rs.getInt("age_months"));
        p.setAgeDays(rs.getInt("age_days"));
        p.setSex(rs.getString("sex"));
        p.setMobile(rs.getString("mobile"));
        p.setEmail(rs.getString("email"));
        p.setAddress(rs.getString("address"));
        p.setDoctorId(rs.getInt("doctor_id"));
        p.setDoctorName(rs.getString("doctor_name"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }

    private static final String BASE_SELECT =
        "SELECT p.*, d.name AS doctor_name FROM patients p " +
        "LEFT JOIN doctors d ON p.doctor_id = d.doctor_id ";

    @Override
    public int addPatient(Patient patient) {
        String sql = "INSERT INTO patients (initial, name, age_years, age_months, age_days, sex, mobile, email, address, doctor_id, created_by) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, patient.getInitial());
            ps.setString(2, patient.getName());
            ps.setInt(3, patient.getAgeYears());
            ps.setInt(4, patient.getAgeMonths());
            ps.setInt(5, patient.getAgeDays());
            ps.setString(6, patient.getSex());
            ps.setString(7, patient.getMobile());
            ps.setString(8, patient.getEmail());
            ps.setString(9, patient.getAddress());
            if (patient.getDoctorId() > 0) ps.setInt(10, patient.getDoctorId()); else ps.setNull(10, Types.INTEGER);
            ps.setInt(11, patient.getCreatedBy());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    int newId = rs.getInt(1);
                    // Auto-generate a patient number in the style YYMM + zero-padded id, e.g. 26070059
                    String yymm = new java.text.SimpleDateFormat("yyMM").format(new java.util.Date());
                    String patientNo = yymm + String.format("%04d", newId);
                    assignPatientNo(newId, patientNo);
                    return newId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public void assignPatientNo(int patientId, String patientNo) {
        String sql = "UPDATE patients SET patient_no = ? WHERE patient_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, patientNo);
            ps.setInt(2, patientId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY p.created_at DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Patient getPatientById(int patientId) {
        String sql = BASE_SELECT + " WHERE p.patient_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Patient> searchPatients(String name, String patientNo, String mobile, String email) {
        List<Patient> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<String> params = new ArrayList<>();

        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND p.name LIKE ? ");
            params.add("%" + name.trim() + "%");
        }
        if (patientNo != null && !patientNo.trim().isEmpty()) {
            sql.append(" AND p.patient_no LIKE ? ");
            params.add("%" + patientNo.trim() + "%");
        }
        if (mobile != null && !mobile.trim().isEmpty()) {
            sql.append(" AND p.mobile LIKE ? ");
            params.add("%" + mobile.trim() + "%");
        }
        if (email != null && !email.trim().isEmpty()) {
            sql.append(" AND p.email LIKE ? ");
            params.add("%" + email.trim() + "%");
        }
        sql.append(" ORDER BY p.created_at DESC");

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
