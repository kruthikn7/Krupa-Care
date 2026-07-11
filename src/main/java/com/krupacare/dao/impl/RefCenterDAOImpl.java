package com.krupacare.dao.impl;

import com.krupacare.dao.RefCenterDAO;
import com.krupacare.model.RefCenter;
import com.krupacare.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RefCenterDAOImpl implements RefCenterDAO {

    @Override
    public int addRefCenter(RefCenter refCenter) {
        String sql = "INSERT INTO ref_centers (name, phone) VALUES (?,?)";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, refCenter.getName());
            ps.setString(2, refCenter.getPhone());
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
    public List<RefCenter> getAllRefCenters() {
        List<RefCenter> list = new ArrayList<>();
        String sql = "SELECT * FROM ref_centers ORDER BY name";
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RefCenter r = new RefCenter();
                r.setRefCenterId(rs.getInt("ref_center_id"));
                r.setName(rs.getString("name"));
                r.setPhone(rs.getString("phone"));
                list.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
