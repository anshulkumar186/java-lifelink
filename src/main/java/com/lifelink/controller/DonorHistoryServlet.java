package com.lifelink.controller;

import com.lifelink.dao.DonationDAO;
import com.lifelink.dao.DonorDAO;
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
 * Displays the logged-in donor's complete personal blood donation history.
 */
@WebServlet(urlPatterns = {"/donor/history"})
public class DonorHistoryServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();
    private final DonationDAO donationDAO = new DonationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("currentUser");
        try {
            Donor donor = donorDAO.findByUserId(currentUser.getUserId());
            if (donor == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Donor profile not found.");
                return;
            }
            List<Donation> donations = donationDAO.findByDonorId(donor.getDonorId());
            req.setAttribute("donor", donor);
            req.setAttribute("donations", donations);
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/donor/history.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading donor donation history", e);
            throw new ServletException("Unable to load donation history.", e);
        }
    }
}
