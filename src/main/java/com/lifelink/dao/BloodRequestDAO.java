package com.lifelink.dao;

import com.lifelink.model.BloodRequest;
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
 * JDBC Data Access Object for the blood_requests table.
 */
public class BloodRequestDAO {

    private static final String BASE_SELECT =
            "SELECT r.request_id, r.requester_id, r.donor_id, r.patient_name, r.blood_group, "
            + "r.units_required, r.hospital_name, r.city, r.contact_phone, r.urgency, "
            + "r.required_date, r.reason, r.status, r.admin_notes, r.created_at, r.updated_at, "
            + "u.full_name AS requester_name, u.email AS requester_email, "
            + "du.full_name AS targeted_donor_name "
            + "FROM blood_requests r "
            + "INNER JOIN users u ON r.requester_id = u.user_id "
            + "LEFT JOIN donors d ON r.donor_id = d.donor_id "
            + "LEFT JOIN users du ON d.user_id = du.user_id ";

    public int createRequest(BloodRequest req) throws SQLException {
        String sql = "INSERT INTO blood_requests "
                + "(requester_id, donor_id, patient_name, blood_group, units_required, hospital_name, "
                + "city, contact_phone, urgency, required_date, reason, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, req.getRequesterId());
            if (req.getDonorId() != null) {
                ps.setInt(2, req.getDonorId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, req.getPatientName());
            ps.setString(4, req.getBloodGroup());
            ps.setInt(5, req.getUnitsRequired());
            ps.setString(6, req.getHospitalName());
            ps.setString(7, req.getCity());
            ps.setString(8, req.getContactPhone());
            ps.setString(9, req.getUrgency());
            ps.setDate(10, req.getRequiredDate());
            ps.setString(11, req.getReason());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new SQLException("Creating blood request failed, no generated ID.");
            }
        }
    }

    public BloodRequest findById(int requestId) throws SQLException {
        String sql = BASE_SELECT + "WHERE r.request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<BloodRequest> findByRequesterId(int requesterId) throws SQLException {
        String sql = BASE_SELECT + "WHERE r.requester_id = ? ORDER BY r.created_at DESC";
        List<BloodRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requesterId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Returns active requests matching a donor's blood group or directly targeted to that donor.
     */
    public List<BloodRequest> findMatchingForDonor(int donorId, String bloodGroup, String city) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE r.status IN ('PENDING', 'APPROVED') "
                + "AND (r.donor_id = ? OR r.blood_group = ?) "
                + "ORDER BY (r.donor_id = ?) DESC, "
                + "(LOWER(r.city) = LOWER(?)) DESC, "
                + "FIELD(r.urgency, 'CRITICAL', 'URGENT', 'NORMAL'), r.required_date ASC "
                + "LIMIT 12";
        List<BloodRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, donorId);
            ps.setString(2, bloodGroup);
            ps.setInt(3, donorId);
            ps.setString(4, city == null ? "" : city);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<BloodRequest> findAllForAdmin(String status, String bloodGroup, String urgency) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (!ValidationUtil.isBlank(status) && !"ALL".equalsIgnoreCase(status)) {
            sql.append("AND r.status = ? ");
            params.add(status.trim().toUpperCase());
        }
        if (!ValidationUtil.isBlank(bloodGroup) && !"ALL".equalsIgnoreCase(bloodGroup)) {
            sql.append("AND r.blood_group = ? ");
            params.add(bloodGroup.trim().toUpperCase());
        }
        if (!ValidationUtil.isBlank(urgency) && !"ALL".equalsIgnoreCase(urgency)) {
            sql.append("AND r.urgency = ? ");
            params.add(urgency.trim().toUpperCase());
        }

        sql.append("ORDER BY FIELD(r.status, 'PENDING', 'APPROVED', 'FULFILLED', 'REJECTED', 'CANCELLED'), ")
           .append("FIELD(r.urgency, 'CRITICAL', 'URGENT', 'NORMAL'), r.created_at DESC");

        List<BloodRequest> list = new ArrayList<>();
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

    public List<BloodRequest> findRecentUrgent(int limit) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE r.status IN ('PENDING', 'APPROVED') "
                + "ORDER BY FIELD(r.urgency, 'CRITICAL', 'URGENT', 'NORMAL'), r.required_date ASC LIMIT ?";
        List<BloodRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean cancelByRequester(int requestId, int requesterId) throws SQLException {
        String sql = "UPDATE blood_requests SET status = 'CANCELLED' "
                + "WHERE request_id = ? AND requester_id = ? AND status IN ('PENDING', 'APPROVED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ps.setInt(2, requesterId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatusAndNotes(int requestId, String status, String adminNotes) throws SQLException {
        String sql = "UPDATE blood_requests SET status = ?, admin_notes = ? WHERE request_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, adminNotes);
            ps.setInt(3, requestId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Atomically fulfills a blood request, logs the completed donation,
     * and updates the donor's last_donation_date.
     */
    public boolean fulfillRequestWithDonation(int requestId, int donorId, int unitsDonated,
                                              Date donationDate, String remarks,
                                              int adminUserId, String adminNotes) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String fetchSql = "SELECT blood_group, hospital_name, city, status FROM blood_requests WHERE request_id = ? FOR UPDATE";
            String bloodGroup;
            String hospitalName;
            String city;
            String currentStatus;

            try (PreparedStatement ps = conn.prepareStatement(fetchSql)) {
                ps.setInt(1, requestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    bloodGroup = rs.getString("blood_group");
                    hospitalName = rs.getString("hospital_name");
                    city = rs.getString("city");
                    currentStatus = rs.getString("status");
                }
            }

            if ("CANCELLED".equalsIgnoreCase(currentStatus) || "REJECTED".equalsIgnoreCase(currentStatus)) {
                conn.rollback();
                return false;
            }

            String updReqSql = "UPDATE blood_requests SET status = 'FULFILLED', donor_id = ?, admin_notes = ? WHERE request_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updReqSql)) {
                ps.setInt(1, donorId);
                ps.setString(2, adminNotes);
                ps.setInt(3, requestId);
                ps.executeUpdate();
            }

            DonationDAO donationDAO = new DonationDAO();
            donationDAO.insertInternal(conn, donorId, requestId, bloodGroup, unitsDonated,
                    donationDate, hospitalName, city, remarks, adminUserId);

            DonorDAO donorDAO = new DonorDAO();
            donorDAO.updateLastDonationDate(conn, donorId, donationDate);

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

    public int countAll() throws SQLException {
        return countQuery("SELECT COUNT(*) FROM blood_requests", null);
    }

    public int countByStatus(String status) throws SQLException {
        return countQuery("SELECT COUNT(*) FROM blood_requests WHERE status = ?", status);
    }

    private int countQuery(String sql, String param) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private BloodRequest mapRow(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setRequestId(rs.getInt("request_id"));
        r.setRequesterId(rs.getInt("requester_id"));
        int donorId = rs.getInt("donor_id");
        r.setDonorId(rs.wasNull() ? null : donorId);
        r.setPatientName(rs.getString("patient_name"));
        r.setBloodGroup(rs.getString("blood_group"));
        r.setUnitsRequired(rs.getInt("units_required"));
        r.setHospitalName(rs.getString("hospital_name"));
        r.setCity(rs.getString("city"));
        r.setContactPhone(rs.getString("contact_phone"));
        r.setUrgency(rs.getString("urgency"));
        r.setRequiredDate(rs.getDate("required_date"));
        r.setReason(rs.getString("reason"));
        r.setStatus(rs.getString("status"));
        r.setAdminNotes(rs.getString("admin_notes"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setUpdatedAt(rs.getTimestamp("updated_at"));
        r.setRequesterName(rs.getString("requester_name"));
        r.setRequesterEmail(rs.getString("requester_email"));
        r.setTargetedDonorName(rs.getString("targeted_donor_name"));
        return r;
    }
}
