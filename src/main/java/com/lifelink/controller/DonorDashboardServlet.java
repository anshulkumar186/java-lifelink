package com.lifelink.controller;

import com.lifelink.dao.BloodRequestDAO;
import com.lifelink.dao.DonationDAO;
import com.lifelink.dao.DonorDAO;
import com.lifelink.model.BloodRequest;
import com.lifelink.model.Donation;
import com.lifelink.model.Donor;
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
 * Displays the logged-in donor's dashboard, eligibility countdown, matching requests, and recent donations.
 */
@WebServlet(urlPatterns = {"/donor/dashboard"})
public class DonorDashboardServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();
    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("currentUser");
        try {
            Donor donor = donorDAO.findByUserId(currentUser.getUserId());
            if (donor == null) {
                req.setAttribute("errorMessage", "Donor profile not found for this account.");
                req.getRequestDispatcher("/WEB-INF/views/error/404.jsp").forward(req, resp);
                return;
            }

            List<BloodRequest> matchingRequests = requestDAO.findMatchingForDonor(
                    donor.getDonorId(), donor.getBloodGroup(), donor.getCity());
            List<Donation> recentDonations = donationDAO.findByDonorId(donor.getDonorId());

            req.setAttribute("donor", donor);
            req.setAttribute("matchingRequests", matchingRequests);
            req.setAttribute("recentDonations", recentDonations);
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/donor/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading donor dashboard", e);
            throw new ServletException("Unable to load donor dashboard.", e);
        }
    }
}
