package com.krupacare.dao.impl;

import com.krupacare.dao.BillDAO;
import com.krupacare.model.Bill;
import com.krupacare.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BillDAOImpl implements BillDAO {

    private static final String BASE_SELECT =
        "SELECT b.*, p.name AS patient_name, p.patient_no AS patient_no, " +
        "d.name AS doctor_name, rc.name AS ref_center_name " +
        "FROM bills b " +
        "JOIN patients p ON b.patient_id = p.patient_id " +
        "LEFT JOIN doctors d ON b.doctor_id = d.doctor_id " +
        "LEFT JOIN ref_centers rc ON b.ref_center_id = rc.ref_center_id ";

    private Bill mapRow(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBillId(rs.getInt("bill_id"));
        b.setLabNo(rs.getString("lab_no"));
        b.setPatientId(rs.getInt("patient_id"));
        b.setPatientName(rs.getString("patient_name"));
        b.setPatientNo(rs.getString("patient_no"));
        b.setDoctorId(rs.getInt("doctor_id"));
        b.setDoctorName(rs.getString("doctor_name"));
        int refCenterId = rs.getInt("ref_center_id");
        if (!rs.wasNull()) b.setRefCenterId(refCenterId);
        b.setRefCenterName(rs.getString("ref_center_name"));
        b.setRegistrationType(rs.getString("registration_type"));
        b.setInsuranceProvider(rs.getString("insurance_provider"));
        b.setProvisionalDiagnosis(rs.getString("provisional_diagnosis"));
        b.setNotes(rs.getString("notes"));
        b.setRemark(rs.getString("remark"));
        b.setEmergencyFlag(rs.getBoolean("emergency_flag"));
        b.setMlcFlag(rs.getBoolean("mlc_flag"));
        b.setCollectionType(rs.getString("collection_type"));
        b.setBillDate(rs.getTimestamp("bill_date"));
        b.setOrderDate(rs.getDate("order_date"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setAmountPaid(rs.getDouble("amount_paid"));
        b.setPaymentMode(rs.getString("payment_mode"));
        b.setStatus(rs.getString("status"));
        b.setPrinted(rs.getBoolean("printed"));
        b.setCreatedBy(rs.getInt("created_by"));
        return b;
    }

    @Override
    public int addBill(Bill bill) {
        String sql = "INSERT INTO bills (lab_no, patient_id, doctor_id, ref_center_id, registration_type, " +
                     "insurance_provider, provisional_diagnosis, notes, remark, emergency_flag, mlc_flag, " +
                     "collection_type, order_date, total_amount, amount_paid, payment_mode, status, created_by) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, bill.getLabNo());
            ps.setInt(2, bill.getPatientId());
            if (bill.getDoctorId() > 0) ps.setInt(3, bill.getDoctorId()); else ps.setNull(3, Types.INTEGER);
            if (bill.getRefCenterId() != null) ps.setInt(4, bill.getRefCenterId()); else ps.setNull(4, Types.INTEGER);
            ps.setString(5, bill.getRegistrationType() == null ? "OP" : bill.getRegistrationType());
            ps.setString(6, bill.getInsuranceProvider());
            ps.setString(7, bill.getProvisionalDiagnosis());
            ps.setString(8, bill.getNotes());
            ps.setString(9, bill.getRemark());
            ps.setBoolean(10, bill.isEmergencyFlag());
            ps.setBoolean(11, bill.isMlcFlag());
            ps.setString(12, bill.getCollectionType() == null ? "Office" : bill.getCollectionType());
            if (bill.getOrderDate() != null) ps.setDate(13, bill.getOrderDate());
            else ps.setDate(13, new java.sql.Date(System.currentTimeMillis()));
            ps.setDouble(14, bill.getTotalAmount());
            ps.setDouble(15, bill.getAmountPaid());
            ps.setString(16, bill.getPaymentMode());
            ps.setString(17, bill.getStatus() == null ? "PAID" : bill.getStatus());
            ps.setInt(18, bill.getCreatedBy());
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
    public List<Bill> getBillsByDate(String date) {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE DATE(b.bill_date) = ? ORDER BY b.bill_date DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Bill> getBillsByDateRange(String fromDate, String toDate) {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE DATE(b.bill_date) BETWEEN ? AND ? ORDER BY b.bill_date DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Bill> getBillsByMonth(int year, int month) {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE YEAR(b.bill_date) = ? AND MONTH(b.bill_date) = ? ORDER BY b.bill_date DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Bill> getBillsByYear(int year) {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE YEAR(b.bill_date) = ? ORDER BY b.bill_date DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Bill> getBillsByPatient(int patientId) {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE b.patient_id = ? ORDER BY b.bill_date DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Bill> getRecentBills(int limit) {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY b.bill_date DESC LIMIT ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<Bill> searchBills(String patientName, String patientNo, String billId, String labNo, String status) {
        List<Bill> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<String> params = new ArrayList<>();

        if (patientName != null && !patientName.trim().isEmpty()) {
            sql.append(" AND (p.name LIKE ? OR p.mobile LIKE ?) ");
            params.add("%" + patientName.trim() + "%");
            params.add("%" + patientName.trim() + "%");
        }
        if (patientNo != null && !patientNo.trim().isEmpty()) {
            sql.append(" AND p.patient_no LIKE ? ");
            params.add("%" + patientNo.trim() + "%");
        }
        if (billId != null && !billId.trim().isEmpty()) {
            sql.append(" AND b.bill_id = ? ");
            params.add(billId.trim());
        }
        if (labNo != null && !labNo.trim().isEmpty()) {
            sql.append(" AND b.lab_no LIKE ? ");
            params.add("%" + labNo.trim() + "%");
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND b.status = ? ");
            params.add(status.trim());
        }
        sql.append(" ORDER BY b.bill_date DESC LIMIT 200");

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

    @Override
    public List<Bill> getDueBills() {
        List<Bill> list = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE b.status = 'DUE' ORDER BY b.bill_date DESC";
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
    public void markPrinted(int billId) {
        String sql = "UPDATE bills SET printed = 1 WHERE bill_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Map<String, Double> getCategoryWiseTotal(String fromDate, String toDate) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT bi.category AS category, SUM(bi.price) AS total " +
                     "FROM bill_items bi JOIN bills b ON bi.bill_id = b.bill_id " +
                     "WHERE DATE(b.bill_date) BETWEEN ? AND ? " +
                     "GROUP BY bi.category ORDER BY total DESC";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("category"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    @Override
    public double getTotalRevenue(String fromDate, String toDate) {
        String sql = "SELECT SUM(total_amount) AS total FROM bills WHERE DATE(bill_date) BETWEEN ? AND ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}
