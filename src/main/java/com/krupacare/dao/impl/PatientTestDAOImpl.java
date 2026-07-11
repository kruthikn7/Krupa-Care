package com.krupacare.dao.impl;

import com.krupacare.dao.PatientTestDAO;
import com.krupacare.model.PatientTest;
import com.krupacare.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientTestDAOImpl implements PatientTestDAO {

    @Override
    public int addPatientTest(PatientTest pt) {
        String sql = "INSERT INTO patient_tests (patient_id, bill_id, test_id, result, report_path, status) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pt.getPatientId());
            if (pt.getBillId() != null) ps.setInt(2, pt.getBillId()); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, pt.getTestId());
            ps.setString(4, pt.getResult());
            ps.setString(5, pt.getReportPath());
            ps.setString(6, pt.getStatus() == null ? "PENDING" : pt.getStatus());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public List<PatientTest> getTestsByPatient(int patientId) {
        List<PatientTest> list = new ArrayList<>();
        String sql = "SELECT pt.*, t.test_name, t.price FROM patient_tests pt " +
                     "JOIN tests t ON pt.test_id = t.test_id " +
                     "WHERE pt.patient_id = ? ORDER BY pt.test_date DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<PatientTest> getTestsByBill(int billId) {
        List<PatientTest> list = new ArrayList<>();
        String sql = "SELECT pt.*, t.test_name, t.price FROM patient_tests pt " +
                     "JOIN tests t ON pt.test_id = t.test_id " +
                     "WHERE pt.bill_id = ? ORDER BY pt.test_date";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private PatientTest mapRow(ResultSet rs) throws SQLException {
        PatientTest pt = new PatientTest();
        pt.setPtId(rs.getInt("pt_id"));
        pt.setPatientId(rs.getInt("patient_id"));
        int billId = rs.getInt("bill_id");
        if (!rs.wasNull()) pt.setBillId(billId);
        pt.setTestId(rs.getInt("test_id"));
        pt.setTestName(rs.getString("test_name"));
        pt.setPrice(rs.getDouble("price"));
        pt.setTestDate(rs.getTimestamp("test_date"));
        pt.setResult(rs.getString("result"));
        pt.setReportPath(rs.getString("report_path"));
        pt.setStatus(rs.getString("status"));
        return pt;
    }

    @Override
    public boolean updateResult(int ptId, String result, String reportPath, String status) {
        String sql = "UPDATE patient_tests SET result = ?, report_path = ?, status = ? WHERE pt_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, result);
            ps.setString(2, reportPath);
            ps.setString(3, status);
            ps.setInt(4, ptId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
