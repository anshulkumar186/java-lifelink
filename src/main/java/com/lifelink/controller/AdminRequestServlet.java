package com.lifelink.controller;

import com.lifelink.dao.BloodRequestDAO;
import com.lifelink.dao.DonorDAO;
import com.lifelink.model.BloodRequest;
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
import java.util.Optional;

/**
 * Admin controller for reviewing, approving, rejecting, and fulfilling blood requests.
 * Fulfilling a request runs atomically: updates request status, logs donation, and updates donor eligibility date.
 */
@WebServlet(urlPatterns = {"/admin/requests"})
public class AdminRequestServlet extends HttpServlet {

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonorDAO donorDAO = new DonorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String status = ValidationUtil.trim(req.getParameter("status"));
        String bloodGroup = ValidationUtil.trim(req.getParameter("bloodGroup"));
        String urgency = ValidationUtil.trim(req.getParameter("urgency"));

        if (status.isEmpty()) status = "ALL";
        if (bloodGroup.isEmpty()) bloodGroup = "ALL";
        if (urgency.isEmpty()) urgency = "ALL";

        try {
            List<BloodRequest> requests = requestDAO.findAllForAdmin(status, bloodGroup, urgency);
            List<Donor> allDonors = donorDAO.findAllForAdmin("ALL", "", "ALL");

            req.setAttribute("requests", requests);
            req.setAttribute("allDonors", allDonors);
            req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
            req.setAttribute("selectedStatus", status);
            req.setAttribute("selectedBloodGroup", bloodGroup);
            req.setAttribute("selectedUrgency", urgency);
            req.setAttribute("today", LocalDate.now().toString());
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/admin/requests.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading admin requests", e);
            throw new ServletException("Unable to load blood requests.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.setFlash(req, "error", "Invalid session token. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/admin/requests");
            return;
        }

        User admin = (User) req.getSession().getAttribute("currentUser");
        String action = ValidationUtil.trim(req.getParameter("action"));
        Integer requestId = ValidationUtil.parsePositiveInt(req.getParameter("requestId"));
        String adminNotes = ValidationUtil.trim(req.getParameter("adminNotes"));

        if (requestId == null) {
            CsrfUtil.setFlash(req, "error", "Invalid request ID.");
            resp.sendRedirect(req.getContextPath() + "/admin/requests");
            return;
        }

        try {
            if ("approve".equals(action)) {
                String notes = adminNotes.isEmpty() ? "Approved by administrator. Coordinating donor match." : adminNotes;
                if (requestDAO.approve(requestId, notes)) {
                    CsrfUtil.setFlash(req, "success", "Request #" + requestId + " approved.");
                } else {
                    CsrfUtil.setFlash(req, "error", "Only pending requests can be approved.");
                }
            } else if ("reject".equals(action)) {
                String notes = adminNotes.isEmpty() ? "Request could not be approved at this time." : adminNotes;
                if (requestDAO.reject(requestId, notes)) {
                    CsrfUtil.setFlash(req, "warning", "Request #" + requestId + " rejected.");
                } else {
                    CsrfUtil.setFlash(req, "error", "Only open requests can be rejected.");
                }
            } else if ("fulfill".equals(action)) {
                Integer donorId = ValidationUtil.parsePositiveInt(req.getParameter("donorId"));
                Integer unitsDonated = ValidationUtil.parseIntInRange(req.getParameter("unitsDonated"), 1, 5);
                LocalDate donationDate = ValidationUtil.parseDate(req.getParameter("donationDate"));
                String remarks = ValidationUtil.trim(req.getParameter("remarks"));

                if (donorId == null || unitsDonated == null || donationDate == null) {
                    CsrfUtil.setFlash(req, "error", "Please select a valid donor, units (1-5), and donation date.");
                } else if (donationDate.isAfter(LocalDate.now())) {
                    CsrfUtil.setFlash(req, "error", "Donation date cannot be in the future.");
                } else {
                    String notes = adminNotes.isEmpty() ? "Fulfilled and logged in donation history." : adminNotes;
                    Optional<String> refusal = requestDAO.fulfillRequestWithDonation(
                            requestId, donorId, unitsDonated, Date.valueOf(donationDate),
                            remarks.isEmpty() ? "Completed for Request #" + requestId : remarks,
                            admin.getUserId(), notes);
                    if (refusal.isEmpty()) {
                        CsrfUtil.setFlash(req, "success",
                                "Request #" + requestId + " fulfilled and donation record logged!");
                    } else {
                        CsrfUtil.setFlash(req, "error", "Request #" + requestId + " was not fulfilled. " + refusal.get());
                    }
                }
            } else {
                CsrfUtil.setFlash(req, "error", "Unsupported action.");
            }
        } catch (SQLException e) {
            log("Error updating blood request #" + requestId, e);
            CsrfUtil.setFlash(req, "error", "Database error while updating blood request.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/requests");
    }
}
