package com.lifelink.dao;

import com.lifelink.model.Donor;
import com.lifelink.model.User;
import com.lifelink.util.DBConnection;
import com.lifelink.util.ValidationUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for donor profiles and donor search queries.
 */
public class DonorDAO {

    private final UserDAO userDAO = new UserDAO();

    private static final String BASE_SELECT =
            "SELECT d.donor_id, d.user_id, d.blood_group, d.age, d.gender, d.weight_kg, "
            + "d.last_donation_date, d.availability_status, d.medical_notes, d.address, d.created_at, "
            + "u.full_name, u.email, u.phone, u.city, u.is_active, "
            + "COALESCE(dn.cnt, 0) AS total_donations, "
            + "COALESCE(dn.units_sum, 0) AS total_units_donated "
            + "FROM donors d "
            + "INNER JOIN users u ON d.user_id = u.user_id "
            + "LEFT JOIN (SELECT donor_id, COUNT(*) AS cnt, SUM(units_donated) AS units_sum "
            + "           FROM donations GROUP BY donor_id) dn ON d.donor_id = dn.donor_id ";

    /**
     * Registers a new donor atomically across users and donors tables.
     */
    public int registerDonor(User user, Donor donor) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            user.setRole(User.ROLE_DONOR);
            user.setActive(true);
            int userId = userDAO.insert(conn, user);

            String sql = "INSERT INTO donors (user_id, blood_group, age, gender, weight_kg, "
                    + "last_donation_date, availability_status, medical_notes, address) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            int donorId;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setString(2, donor.getBloodGroup());
                ps.setInt(3, donor.getAge());
                ps.setString(4, donor.getGender());
                ps.setDouble(5, donor.getWeightKg());
                if (donor.getLastDonationDate() != null) {
                    ps.setDate(6, donor.getLastDonationDate());
                } else {
                    ps.setNull(6, Types.DATE);
                }
                ps.setString(7, donor.getAvailabilityStatus());
                ps.setString(8, donor.getMedicalNotes());
                ps.setString(9, donor.getAddress());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Creating donor profile failed, no ID returned.");
                    }
                    donorId = keys.getInt(1);
                }
            }

            conn.commit();
            return donorId;
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public Donor findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Donor findById(int donorId) throws SQLException {
        String sql = BASE_SELECT + "WHERE d.donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Searches active donors dynamically by blood group, city, and availability.
     */
    public List<Donor> searchDonors(String bloodGroup, String city, String availability) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE u.is_active = 1 ");
        List<Object> params = new ArrayList<>();

        if (!ValidationUtil.isBlank(bloodGroup) && !"ALL".equalsIgnoreCase(bloodGroup)) {
            sql.append("AND d.blood_group = ? ");
            params.add(bloodGroup.trim().toUpperCase());
        }
        if (!ValidationUtil.isBlank(city)) {
            sql.append("AND LOWER(u.city) LIKE LOWER(?) ");
            params.add("%" + city.trim() + "%");
        }
        if (!ValidationUtil.isBlank(availability) && !"ALL".equalsIgnoreCase(availability)) {
            sql.append("AND d.availability_status = ? ");
            params.add(availability.trim().toUpperCase());
        }

        sql.append("ORDER BY (d.availability_status = 'AVAILABLE') DESC, u.city ASC, u.full_name ASC");

        List<Donor> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lists all donors for Admin management (including inactive accounts).
     */
    public List<Donor> findAllForAdmin(String bloodGroup, String city, String availability) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (!ValidationUtil.isBlank(bloodGroup) && !"ALL".equalsIgnoreCase(bloodGroup)) {
            sql.append("AND d.blood_group = ? ");
            params.add(bloodGroup.trim().toUpperCase());
        }
        if (!ValidationUtil.isBlank(city)) {
            sql.append("AND (LOWER(u.city) LIKE LOWER(?) OR LOWER(u.full_name) LIKE LOWER(?)) ");
            String like = "%" + city.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (!ValidationUtil.isBlank(availability) && !"ALL".equalsIgnoreCase(availability)) {
            sql.append("AND d.availability_status = ? ");
            params.add(availability.trim().toUpperCase());
        }

        sql.append("ORDER BY d.created_at DESC");

        List<Donor> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<String> getDistinctCities() throws SQLException {
        String sql = "SELECT DISTINCT u.city FROM donors d JOIN users u ON d.user_id = u.user_id "
                + "WHERE u.is_active = 1 ORDER BY u.city ASC";
        List<String> cities = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cities.add(rs.getString(1));
            }
        }
        return cities;
    }

    /**
     * Updates both users and donors profile fields inside a single transaction.
     */
    public boolean updateProfile(Donor donor) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            userDAO.updateBasicInfo(conn, donor.getUserId(), donor.getFullName(), donor.getPhone(), donor.getCity());

            String sql = "UPDATE donors SET age = ?, weight_kg = ?, availability_status = ?, "
                    + "last_donation_date = ?, medical_notes = ?, address = ? WHERE donor_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, donor.getAge());
                ps.setDouble(2, donor.getWeightKg());
                ps.setString(3, donor.getAvailabilityStatus());
                if (donor.getLastDonationDate() != null) {
                    ps.setDate(4, donor.getLastDonationDate());
                } else {
                    ps.setNull(4, Types.DATE);
                }
                ps.setString(5, donor.getMedicalNotes());
                ps.setString(6, donor.getAddress());
                ps.setInt(7, donor.getDonorId());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            DBConnection.rollbackQuietly(conn);
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public boolean updateAvailability(int donorId, String status) throws SQLException {
        String sql = "UPDATE donors SET availability_status = ? WHERE donor_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, donorId);
            return ps.executeUpdate() > 0;
        }
    }

    public void updateLastDonationDate(Connection conn, int donorId, Date donationDate) throws SQLException {
        String sql = "UPDATE donors SET last_donation_date = ? "
                + "WHERE donor_id = ? AND (last_donation_date IS NULL OR last_donation_date < ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, donationDate);
            ps.setInt(2, donorId);
            ps.setDate(3, donationDate);
            ps.executeUpdate();
        }
    }

    public Map<String, Integer> getBloodGroupDistribution() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String bg : ValidationUtil.BLOOD_GROUPS) {
            map.put(bg, 0);
        }
        String sql = "SELECT d.blood_group, COUNT(*) AS cnt FROM donors d "
                + "JOIN users u ON d.user_id = u.user_id "
                + "WHERE u.is_active = 1 AND d.availability_status = 'AVAILABLE' "
                + "GROUP BY d.blood_group";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("blood_group"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donors";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countAvailable() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donors d JOIN users u ON d.user_id = u.user_id "
                + "WHERE u.is_active = 1 AND d.availability_status = 'AVAILABLE'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Donor mapRow(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setDonorId(rs.getInt("donor_id"));
        d.setUserId(rs.getInt("user_id"));
        d.setBloodGroup(rs.getString("blood_group"));
        d.setAge(rs.getInt("age"));
        d.setGender(rs.getString("gender"));
        d.setWeightKg(rs.getDouble("weight_kg"));
        d.setLastDonationDate(rs.getDate("last_donation_date"));
        d.setAvailabilityStatus(rs.getString("availability_status"));
        d.setMedicalNotes(rs.getString("medical_notes"));
        d.setAddress(rs.getString("address"));
        d.setCreatedAt(rs.getTimestamp("created_at"));
        d.setFullName(rs.getString("full_name"));
        d.setEmail(rs.getString("email"));
        d.setPhone(rs.getString("phone"));
        d.setCity(rs.getString("city"));
        d.setUserActive(rs.getBoolean("is_active"));
        d.setTotalDonations(rs.getInt("total_donations"));
        d.setTotalUnitsDonated(rs.getInt("total_units_donated"));
        return d;
    }
}
