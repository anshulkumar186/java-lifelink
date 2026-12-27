package com.lifelink.controller;

import com.lifelink.dao.BloodRequestDAO;
import com.lifelink.dao.DonationDAO;
import com.lifelink.dao.DonorDAO;
import com.lifelink.model.DashboardStats;
import com.lifelink.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Landing page controller displaying live aggregate statistics from MySQL.
 */
@WebServlet(urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        DashboardStats stats = new DashboardStats();
        try {
            stats.setTotalDonors(donorDAO.countAll());
            stats.setAvailableDonors(donorDAO.countAvailable());
            stats.setFulfilledRequests(requestDAO.countByStatus("FULFILLED"));
            stats.setPendingRequests(requestDAO.countByStatus("PENDING"));
            stats.setTotalDonations(donationDAO.countAll());
            stats.setTotalUnitsDonated(donationDAO.sumUnitsDonated());
            stats.setBloodGroupCounts(donorDAO.getBloodGroupDistribution());
            req.setAttribute("cities", donorDAO.getDistinctCities());
        } catch (SQLException e) {
            log("Failed to load home page stats", e);
            req.setAttribute("errorMessage",
                    "Unable to connect to the database. Please ensure MySQL is running and lifelink schema is imported.");
        }

        req.setAttribute("stats", stats);
        req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
        req.setAttribute("activeNav", "home");
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
