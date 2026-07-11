package com.krupacare.dao.impl;

import com.krupacare.dao.TestDAO;
import com.krupacare.model.TestType;
import com.krupacare.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestDAOImpl implements TestDAO {

    @Override
    public int addTest(TestType test) {
        String sql = "INSERT INTO tests (test_name, category, price) VALUES (?,?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, test.getTestName());
            ps.setString(2, test.getCategory());
            ps.setDouble(3, test.getPrice());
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
    public List<TestType> getAllTests() {
        List<TestType> list = new ArrayList<>();
        String sql = "SELECT * FROM tests ORDER BY category, test_name";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                TestType t = new TestType();
                t.setTestId(rs.getInt("test_id"));
                t.setTestName(rs.getString("test_name"));
                t.setCategory(rs.getString("category"));
                t.setPrice(rs.getDouble("price"));
                list.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public TestType getTestById(int testId) {
        String sql = "SELECT * FROM tests WHERE test_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, testId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                TestType t = new TestType();
                t.setTestId(rs.getInt("test_id"));
                t.setTestName(rs.getString("test_name"));
                t.setCategory(rs.getString("category"));
                t.setPrice(rs.getDouble("price"));
                return t;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<String> getDistinctCategories() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM tests ORDER BY category";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getString("category"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateTest(TestType test) {
        String sql = "UPDATE tests SET test_name = ?, category = ?, price = ? WHERE test_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, test.getTestName());
            ps.setString(2, test.getCategory());
            ps.setDouble(3, test.getPrice());
            ps.setInt(4, test.getTestId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updatePrice(int testId, double price) {
        String sql = "UPDATE tests SET price = ? WHERE test_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, price);
            ps.setInt(2, testId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteTest(int testId) {
        String sql = "DELETE FROM tests WHERE test_id = ?";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, testId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            // will fail if the test is referenced by existing bills/patient_tests (FK constraint) - that's expected
        }
        return false;
    }
}
