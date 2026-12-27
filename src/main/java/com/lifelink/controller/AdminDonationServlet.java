package com.lifelink.controller;

import com.lifelink.dao.DonationDAO;
import com.lifelink.dao.DonorDAO;
import com.lifelink.model.Donation;
import com.lifelink.model.Donor;
import com.lifelink.model.User;
import com.lifelink.util.CsrfUtil;
import com.lifelink.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Admin controller for viewing full donation history and recording voluntary donations.
 */
@WebServlet(urlPatterns = {"/admin/donations"})
public class AdminDonationServlet extends HttpServlet {

    private final DonationDAO donationDAO = new DonationDAO();
    private final DonorDAO donorDAO = new DonorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String bloodGroup = ValidationUtil.trim(req.getParameter("bloodGroup"));
        String query = ValidationUtil.trim(req.getParameter("q"));
        if (bloodGroup.isEmpty()) bloodGroup = "ALL";

        try {
            List<Donation> donations = donationDAO.findAll(bloodGroup, query);
            List<Donor> donors = donorDAO.findAllForAdmin("ALL", "", "ALL");

            req.setAttribute("donations", donations);
            req.setAttribute("donors", donors);
            req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
            req.setAttribute("selectedBloodGroup", bloodGroup);
            req.setAttribute("searchQuery", query);
            req.setAttribute("totalUnits", donationDAO.sumUnitsDonated());
            req.setAttribute("today", LocalDate.now().toString());
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/admin/donations.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading donation history", e);
            throw new ServletException("Unable to load donation history.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.setFlash(req, "error", "Invalid session token. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/admin/donations");
            return;
        }

        User admin = (User) req.getSession().getAttribute("currentUser");
        Integer donorId = ValidationUtil.parsePositiveInt(req.getParameter("donorId"));
        Integer units = ValidationUtil.parseIntInRange(req.getParameter("unitsDonated"), 1, 5);
        LocalDate donationDate = ValidationUtil.parseDate(req.getParameter("donationDate"));
        String hospitalName = ValidationUtil.trim(req.getParameter("hospitalName"));
        String city = ValidationUtil.trim(req.getParameter("city"));
        String remarks = ValidationUtil.trim(req.getParameter("remarks"));

        if (donorId == null || units == null || donationDate == null
                || ValidationUtil.isBlank(hospitalName) || ValidationUtil.isBlank(city)) {
            CsrfUtil.setFlash(req, "error", "Please fill in all required donation fields.");
            resp.sendRedirect(req.getContextPath() + "/admin/donations");
            return;
        }

        if (donationDate.isAfter(LocalDate.now())) {
            CsrfUtil.setFlash(req, "error", "Donation date cannot be in the future.");
            resp.sendRedirect(req.getContextPath() + "/admin/donations");
            return;
        }

        try {
            Donor donor = donorDAO.findById(donorId);
            if (donor == null) {
                CsrfUtil.setFlash(req, "error", "Selected donor was not found.");
                resp.sendRedirect(req.getContextPath() + "/admin/donations");
                return;
            }

            Donation d = new Donation();
            d.setDonorId(donorId);
            d.setBloodGroup(donor.getBloodGroup());
            d.setUnitsDonated(units);
            d.setDonationDate(Date.valueOf(donationDate));
            d.setHospitalName(hospitalName);
            d.setCity(city);
            d.setRemarks(remarks.isEmpty() ? "Voluntary blood donation camp" : remarks);
            d.setRecordedBy(admin.getUserId());

            donationDAO.recordDonation(d);
            CsrfUtil.setFlash(req, "success",
                    "Donation logged for " + donor.getFullName() + " (" + donor.getBloodGroup() + ").");
        } catch (SQLException e) {
            log("Error recording donation", e);
            CsrfUtil.setFlash(req, "error", "Database error while logging donation.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/donations");
    }
}
