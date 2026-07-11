package com.krupacare.dao.impl;

import com.krupacare.dao.BillItemDAO;
import com.krupacare.model.BillItem;
import com.krupacare.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillItemDAOImpl implements BillItemDAO {

    @Override
    public int addBillItem(BillItem item) {
        String sql = "INSERT INTO bill_items (bill_id, test_id, test_name, category, price) VALUES (?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, item.getBillId());
            ps.setInt(2, item.getTestId());
            ps.setString(3, item.getTestName());
            ps.setString(4, item.getCategory());
            ps.setDouble(5, item.getPrice());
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
    public List<BillItem> getItemsByBill(int billId) {
        List<BillItem> list = new ArrayList<>();
        String sql = "SELECT * FROM bill_items WHERE bill_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BillItem bi = new BillItem();
                bi.setBillItemId(rs.getInt("bill_item_id"));
                bi.setBillId(rs.getInt("bill_id"));
                bi.setTestId(rs.getInt("test_id"));
                bi.setTestName(rs.getString("test_name"));
                bi.setCategory(rs.getString("category"));
                bi.setPrice(rs.getDouble("price"));
                list.add(bi);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
