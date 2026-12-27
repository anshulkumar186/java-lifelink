package com.lifelink.controller;

import com.lifelink.dao.DonorDAO;
import com.lifelink.dao.UserDAO;
import com.lifelink.model.Donor;
import com.lifelink.model.User;
import com.lifelink.util.CsrfUtil;
import com.lifelink.util.PasswordUtil;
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
 * Registers a new donor account across users and donors tables atomically.
 */
@WebServlet(urlPatterns = {"/register/donor"})
public class DonorRegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final DonorDAO donorDAO = new DonorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.getOrCreateToken(req.getSession(true));
        req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
        req.getRequestDispatcher("/WEB-INF/views/auth/register-donor.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("errorMessage", "Invalid or expired form session. Please try again.");
            CsrfUtil.getOrCreateToken(req.getSession(true));
            req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
            req.getRequestDispatcher("/WEB-INF/views/auth/register-donor.jsp").forward(req, resp);
            return;
        }

        String fullName = ValidationUtil.trim(req.getParameter("fullName"));
        String email = ValidationUtil.trim(req.getParameter("email"));
        String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
        String city = ValidationUtil.trim(req.getParameter("city"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String bloodGroup = ValidationUtil.trim(req.getParameter("bloodGroup")).toUpperCase();
        String ageStr = ValidationUtil.trim(req.getParameter("age"));
        String gender = ValidationUtil.trim(req.getParameter("gender")).toUpperCase();
        String weightStr = ValidationUtil.trim(req.getParameter("weightKg"));
        String lastDonationStr = ValidationUtil.trim(req.getParameter("lastDonationDate"));
        String availability = ValidationUtil.trim(req.getParameter("availabilityStatus")).toUpperCase();
        String address = ValidationUtil.trim(req.getParameter("address"));
        String medicalNotes = ValidationUtil.trim(req.getParameter("medicalNotes"));

        List<String> errors = new ArrayList<>();
        if (ValidationUtil.isBlank(fullName) || fullName.length() < 2 || !ValidationUtil.maxLen(fullName, 100)) {
            errors.add("Full name must be between 2 and 100 characters.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            errors.add("Please provide a valid email address.");
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            errors.add("Please provide a valid 10 to 15 digit phone number.");
        }
        if (ValidationUtil.isBlank(city) || !ValidationUtil.maxLen(city, 80)) {
            errors.add("Please enter a valid city name.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            errors.add("Password must be between 8 and 100 characters.");
        } else if (!password.equals(confirmPassword)) {
            errors.add("Password and confirm password do not match.");
        }
        if (!ValidationUtil.isValidBloodGroup(bloodGroup)) {
            errors.add("Please select a valid blood group.");
        }
        Integer age = ValidationUtil.parseIntInRange(ageStr, 18, 65);
        if (age == null) {
            errors.add("Donor age must be between 18 and 65 years.");
        }
        if (!ValidationUtil.isValidGender(gender)) {
            errors.add("Please select a valid gender.");
        }
        Double weight = ValidationUtil.parseDoubleInRange(weightStr, 45.0, 250.0);
        if (weight == null) {
            errors.add("Donor weight must be at least 45 kg.");
        }
        if (!ValidationUtil.isValidAvailability(availability)) {
            availability = "AVAILABLE";
        }

        LocalDate lastDonationDate = null;
        if (!ValidationUtil.isBlank(lastDonationStr)) {
            lastDonationDate = ValidationUtil.parseDate(lastDonationStr);
            if (lastDonationDate == null) {
                errors.add("Last donation date is not a valid date.");
            } else if (lastDonationDate.isAfter(LocalDate.now())) {
                errors.add("Last donation date cannot be in the future.");
            }
        }
        if (!ValidationUtil.maxLen(address, 255)) {
            errors.add("Address must not exceed 255 characters.");
        }
        if (!ValidationUtil.maxLen(medicalNotes, 500)) {
            errors.add("Medical notes must not exceed 500 characters.");
        }

        try {
            if (errors.isEmpty() && userDAO.emailExists(email)) {
                errors.add("An account with this email address already exists.");
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
                req.getRequestDispatcher("/WEB-INF/views/auth/register-donor.jsp").forward(req, resp);
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setPhone(phone);
            user.setCity(city);

            Donor donor = new Donor();
            donor.setBloodGroup(bloodGroup);
            donor.setAge(age);
            donor.setGender(gender);
            donor.setWeightKg(weight);
            donor.setLastDonationDate(lastDonationDate != null ? Date.valueOf(lastDonationDate) : null);
            donor.setAvailabilityStatus(availability);
            donor.setAddress(address.isEmpty() ? null : address);
            donor.setMedicalNotes(medicalNotes.isEmpty() ? null : medicalNotes);

            donorDAO.registerDonor(user, donor);
            CsrfUtil.setFlash(req, "success",
                    "Donor registration successful! Please sign in with your email and password.");
            resp.sendRedirect(req.getContextPath() + "/auth/login?role=DONOR");
        } catch (SQLException e) {
            log("Error registering donor", e);
            req.setAttribute("errorMessage", "Unable to complete registration due to a database error.");
            req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
            req.getRequestDispatcher("/WEB-INF/views/auth/register-donor.jsp").forward(req, resp);
        }
    }
}
