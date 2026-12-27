package com.lifelink.controller;

import com.lifelink.dao.BloodRequestDAO;
import com.lifelink.dao.DonationDAO;
import com.lifelink.dao.DonorDAO;
import com.lifelink.dao.UserDAO;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.DashboardStats;
import com.lifelink.model.Donation;
import com.lifelink.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin dashboard controller displaying live system KPIs, blood group distribution,
 * urgent requests, and recent donations.
 */
@WebServlet(urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();
    private final UserDAO userDAO = new UserDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            DashboardStats stats = new DashboardStats();
            stats.setTotalDonors(donorDAO.countAll());
            stats.setAvailableDonors(donorDAO.countAvailable());
            stats.setTotalRequesters(userDAO.countByRole(User.ROLE_REQUESTER));
            stats.setTotalRequests(requestDAO.countAll());
            stats.setPendingRequests(requestDAO.countByStatus("PENDING"));
            stats.setApprovedRequests(requestDAO.countByStatus("APPROVED"));
            stats.setFulfilledRequests(requestDAO.countByStatus("FULFILLED"));
            stats.setTotalDonations(donationDAO.countAll());
            stats.setTotalUnitsDonated(donationDAO.sumUnitsDonated());
            stats.setBloodGroupCounts(donorDAO.getBloodGroupDistribution());

            List<BloodRequest> urgentRequests = requestDAO.findRecentUrgent(6);
            List<Donation> recentDonations = donationDAO.findAll("ALL", "");
            if (recentDonations.size() > 6) {
                recentDonations = recentDonations.subList(0, 6);
            }

            req.setAttribute("stats", stats);
            req.setAttribute("urgentRequests", urgentRequests);
            req.setAttribute("recentDonations", recentDonations);
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading admin dashboard", e);
            throw new ServletException("Unable to load admin dashboard.", e);
        }
    }
}
