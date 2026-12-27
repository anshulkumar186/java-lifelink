package com.lifelink.controller;

import com.lifelink.dao.DonorDAO;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Allows donors to update profile info, medical notes, and quick availability toggle.
 */
@WebServlet(urlPatterns = {"/donor/profile"})
public class DonorProfileServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();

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
            req.setAttribute("donor", donor);
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/donor/profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading donor profile", e);
            throw new ServletException("Unable to load donor profile.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.setFlash(req, "error", "Invalid session token. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/donor/profile");
            return;
        }

        User currentUser = (User) req.getSession().getAttribute("currentUser");
        String action = ValidationUtil.trim(req.getParameter("action"));

        try {
            Donor donor = donorDAO.findByUserId(currentUser.getUserId());
            if (donor == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Donor profile not found.");
                return;
            }

            // Quick availability toggle from dashboard
            if ("toggleAvailability".equals(action)) {
                String nextStatus = donor.isAvailable() ? "UNAVAILABLE" : "AVAILABLE";
                donorDAO.updateAvailability(donor.getDonorId(), nextStatus);
                CsrfUtil.setFlash(req, "success", "Availability status updated to " + nextStatus + ".");
                resp.sendRedirect(req.getContextPath() + "/donor/dashboard");
                return;
            }

            String fullName = ValidationUtil.trim(req.getParameter("fullName"));
            String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
            String city = ValidationUtil.trim(req.getParameter("city"));
            Integer age = ValidationUtil.parseIntInRange(req.getParameter("age"), 18, 65);
            Double weight = ValidationUtil.parseDoubleInRange(req.getParameter("weightKg"), 45.0, 250.0);
            String availability = ValidationUtil.trim(req.getParameter("availabilityStatus")).toUpperCase();
            String lastDonationStr = ValidationUtil.trim(req.getParameter("lastDonationDate"));
            String address = ValidationUtil.trim(req.getParameter("address"));
            String medicalNotes = ValidationUtil.trim(req.getParameter("medicalNotes"));

            List<String> errors = new ArrayList<>();
            if (ValidationUtil.isBlank(fullName) || fullName.length() < 2 || !ValidationUtil.maxLen(fullName, 100)) {
                errors.add("Full name must be between 2 and 100 characters.");
            }
            if (!ValidationUtil.isValidPhone(phone)) {
                errors.add("Please provide a valid 10 to 15 digit phone number.");
            }
            if (ValidationUtil.isBlank(city) || !ValidationUtil.maxLen(city, 80)) {
                errors.add("Please enter a valid city.");
            }
            if (age == null) {
                errors.add("Age must be between 18 and 65 years.");
            }
            if (weight == null) {
                errors.add("Weight must be at least 45 kg.");
            }
            if (!ValidationUtil.isValidAvailability(availability)) {
                availability = "AVAILABLE";
            }

            LocalDate lastDate = null;
            if (!ValidationUtil.isBlank(lastDonationStr)) {
                lastDate = ValidationUtil.parseDate(lastDonationStr);
                if (lastDate == null || lastDate.isAfter(LocalDate.now())) {
                    errors.add("Last donation date must be a valid date not in the future.");
                }
            }
            if (!ValidationUtil.maxLen(address, 255)) {
                errors.add("Address must not exceed 255 characters.");
            }
            if (!ValidationUtil.maxLen(medicalNotes, 500)) {
                errors.add("Medical notes must not exceed 500 characters.");
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("donor", donor);
                req.setAttribute("activeNav", "dashboard");
                req.getRequestDispatcher("/WEB-INF/views/donor/profile.jsp").forward(req, resp);
                return;
            }

            donor.setFullName(fullName);
            donor.setPhone(phone);
            donor.setCity(city);
            donor.setAge(age);
            donor.setWeightKg(weight);
            donor.setAvailabilityStatus(availability);
            donor.setLastDonationDate(lastDate != null ? Date.valueOf(lastDate) : null);
            donor.setAddress(address.isEmpty() ? null : address);
            donor.setMedicalNotes(medicalNotes.isEmpty() ? null : medicalNotes);

            donorDAO.updateProfile(donor);

            // Sync updated name/city/phone in session object
            currentUser.setFullName(fullName);
            currentUser.setPhone(phone);
            currentUser.setCity(city);

            CsrfUtil.setFlash(req, "success", "Your donor profile has been updated.");
            resp.sendRedirect(req.getContextPath() + "/donor/profile");
        } catch (SQLException e) {
            log("Error updating donor profile", e);
            throw new ServletException("Unable to update donor profile.", e);
        }
    }
}
