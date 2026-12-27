package com.lifelink.dao;

import com.lifelink.model.Donation;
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
import java.util.List;

/**
 * JDBC Data Access Object for the donations table.
 */
public class DonationDAO {

    private static final String BASE_SELECT =
            "SELECT dn.donation_id, dn.donor_id, dn.request_id, dn.blood_group, dn.units_donated, "
            + "dn.donation_date, dn.hospital_name, dn.city, dn.remarks, dn.recorded_by, dn.created_at, "
            + "du.full_name AS donor_name, du.phone AS donor_phone, "
            + "br.patient_name, au.full_name AS recorded_by_name "
            + "FROM donations dn "
            + "INNER JOIN donors d ON dn.donor_id = d.donor_id "
            + "INNER JOIN users du ON d.user_id = du.user_id "
            + "LEFT JOIN blood_requests br ON dn.request_id = br.request_id "
            + "LEFT JOIN users au ON dn.recorded_by = au.user_id ";

    /**
     * Records a standalone donation and updates the donor's last_donation_date atomically.
     */
    public int recordDonation(Donation donation) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int donationId = insertInternal(conn,
                    donation.getDonorId(),
                    donation.getRequestId(),
                    donation.getBloodGroup(),
                    donation.getUnitsDonated(),
                    donation.getDonationDate(),
                    donation.getHospitalName(),
                    donation.getCity(),
                    donation.getRemarks(),
                    donation.getRecordedBy());

            DonorDAO donorDAO = new DonorDAO();
            donorDAO.updateLastDonationDate(conn, donation.getDonorId(), donation.getDonationDate());

            conn.commit();
            return donationId;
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

    int insertInternal(Connection conn, int donorId, Integer requestId, String bloodGroup,
                       int unitsDonated, Date donationDate, String hospitalName,
                       String city, String remarks, Integer recordedBy) throws SQLException {
        String sql = "INSERT INTO donations "
                + "(donor_id, request_id, blood_group, units_donated, donation_date, "
                + "hospital_name, city, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, donorId);
            if (requestId != null) {
                ps.setInt(2, requestId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, bloodGroup);
            ps.setInt(4, unitsDonated);
            ps.setDate(5, donationDate);
            ps.setString(6, hospitalName);
            ps.setString(7, city);
            ps.setString(8, remarks);
            if (recordedBy != null) {
                ps.setInt(9, recordedBy);
            } else {
                ps.setNull(9, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Inserting donation record failed, no generated ID.");
            }
        }
    }

    public List<Donation> findByDonorId(int donorId) throws SQLException {
        String sql = BASE_SELECT + "WHERE dn.donor_id = ? ORDER BY dn.donation_date DESC, dn.donation_id DESC";
        List<Donation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Donation> findAll(String bloodGroup, String city) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (!ValidationUtil.isBlank(bloodGroup) && !"ALL".equalsIgnoreCase(bloodGroup)) {
            sql.append("AND dn.blood_group = ? ");
            params.add(bloodGroup.trim().toUpperCase());
        }
        if (!ValidationUtil.isBlank(city)) {
            sql.append("AND (LOWER(dn.city) LIKE LOWER(?) OR LOWER(du.full_name) LIKE LOWER(?)) ");
            String like = "%" + city.trim() + "%";
            params.add(like);
            params.add(like);
        }

        sql.append("ORDER BY dn.donation_date DESC, dn.donation_id DESC");

        List<Donation> list = new ArrayList<>();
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

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM donations";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int sumUnitsDonated() throws SQLException {
        String sql = "SELECT COALESCE(SUM(units_donated), 0) FROM donations";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Donation mapRow(ResultSet rs) throws SQLException {
        Donation d = new Donation();
        d.setDonationId(rs.getInt("donation_id"));
        d.setDonorId(rs.getInt("donor_id"));
        int reqId = rs.getInt("request_id");
        d.setRequestId(rs.wasNull() ? null : reqId);
        d.setBloodGroup(rs.getString("blood_group"));
        d.setUnitsDonated(rs.getInt("units_donated"));
        d.setDonationDate(rs.getDate("donation_date"));
        d.setHospitalName(rs.getString("hospital_name"));
        d.setCity(rs.getString("city"));
        d.setRemarks(rs.getString("remarks"));
        int recBy = rs.getInt("recorded_by");
        d.setRecordedBy(rs.wasNull() ? null : recBy);
        d.setCreatedAt(rs.getTimestamp("created_at"));
        d.setDonorName(rs.getString("donor_name"));
        d.setDonorPhone(rs.getString("donor_phone"));
        d.setPatientName(rs.getString("patient_name"));
        d.setRecordedByName(rs.getString("recorded_by_name"));
        return d;
    }
}
