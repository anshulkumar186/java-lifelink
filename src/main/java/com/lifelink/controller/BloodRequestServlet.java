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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Handles creating, tracking, and cancelling blood donation requests.
 */
@WebServlet(urlPatterns = {"/requests/new", "/requests/track", "/requests/cancel"})
public class BloodRequestServlet extends HttpServlet {

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();
    private final DonorDAO donorDAO = new DonorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        User currentUser = (User) req.getSession().getAttribute("currentUser");

        try {
            if ("/requests/new".equals(path)) {
                Integer donorId = ValidationUtil.parsePositiveInt(req.getParameter("donorId"));
                if (donorId != null) {
                    Donor targetDonor = donorDAO.findById(donorId);
                    req.setAttribute("targetDonor", targetDonor);
                }
                req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
                req.setAttribute("prefillBloodGroup", ValidationUtil.trim(req.getParameter("bloodGroup")));
                req.setAttribute("prefillCity", ValidationUtil.trim(req.getParameter("city")));
                req.setAttribute("defaultDate", LocalDate.now().plusDays(1).toString());
                req.setAttribute("activeNav", "newRequest");
                req.getRequestDispatcher("/WEB-INF/views/requests/new.jsp").forward(req, resp);
                return;
            }

            if ("/requests/track".equals(path)) {
                String requestIdParam = ValidationUtil.trim(req.getParameter("requestId"));
                List<BloodRequest> results;

                if (!requestIdParam.isEmpty()) {
                    Integer requestId = ValidationUtil.parsePositiveInt(requestIdParam);
                    if (requestId == null) {
                        req.setAttribute("errorMessage", "Please enter a valid numeric Request ID.");
                        results = Collections.emptyList();
                    } else {
                        BloodRequest found = requestDAO.findById(requestId);
                        if (found != null && (currentUser.isAdmin() || found.getRequesterId() == currentUser.getUserId())) {
                            results = Collections.singletonList(found);
                        } else if (found != null) {
                            req.setAttribute("errorMessage", "You can only track requests submitted by your account.");
                            results = Collections.emptyList();
                        } else {
                            req.setAttribute("errorMessage", "No blood request found with ID #" + requestId + ".");
                            results = Collections.emptyList();
                        }
                    }
                    req.setAttribute("searchRequestId", requestIdParam);
                } else if (currentUser.isAdmin()) {
                    results = requestDAO.findAllForAdmin("ALL", "ALL", "ALL");
                } else {
                    results = requestDAO.findByRequesterId(currentUser.getUserId());
                }

                req.setAttribute("requests", results);
                req.setAttribute("activeNav", "track");
                req.getRequestDispatcher("/WEB-INF/views/requests/track.jsp").forward(req, resp);
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/requests/track");
        } catch (SQLException e) {
            log("Error handling blood request GET " + path, e);
            throw new ServletException("Unable to load blood request data.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        User currentUser = (User) req.getSession().getAttribute("currentUser");

        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.setFlash(req, "error", "Invalid or expired form session. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/requests/track");
            return;
        }

        try {
            if ("/requests/cancel".equals(path)) {
                Integer requestId = ValidationUtil.parsePositiveInt(req.getParameter("requestId"));
                if (requestId != null && requestDAO.cancelByRequester(requestId, currentUser.getUserId())) {
                    CsrfUtil.setFlash(req, "success", "Request #" + requestId + " has been cancelled.");
                } else {
                    CsrfUtil.setFlash(req, "error", "Unable to cancel this request (it may already be fulfilled or closed).");
                }
                resp.sendRedirect(req.getContextPath() + "/requests/track");
                return;
            }

            if ("/requests/new".equals(path)) {
                handleCreate(req, resp, currentUser);
                return;
            }

            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        } catch (SQLException e) {
            log("Error handling blood request POST " + path, e);
            throw new ServletException("Unable to process blood request.", e);
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, User currentUser)
            throws SQLException, ServletException, IOException {
        String patientName = ValidationUtil.trim(req.getParameter("patientName"));
        String bloodGroup = ValidationUtil.trim(req.getParameter("bloodGroup")).toUpperCase();
        Integer units = ValidationUtil.parseIntInRange(req.getParameter("unitsRequired"), 1, 10);
        String hospitalName = ValidationUtil.trim(req.getParameter("hospitalName"));
        String city = ValidationUtil.trim(req.getParameter("city"));
        String contactPhone = ValidationUtil.normalizePhone(req.getParameter("contactPhone"));
        String urgency = ValidationUtil.trim(req.getParameter("urgency")).toUpperCase();
        String requiredDateStr = ValidationUtil.trim(req.getParameter("requiredDate"));
        String reason = ValidationUtil.trim(req.getParameter("reason"));
        Integer donorId = ValidationUtil.parsePositiveInt(req.getParameter("donorId"));

        List<String> errors = new ArrayList<>();
        if (ValidationUtil.isBlank(patientName) || !ValidationUtil.maxLen(patientName, 100)) {
            errors.add("Patient name is required (max 100 characters).");
        }
        if (!ValidationUtil.isValidBloodGroup(bloodGroup)) {
            errors.add("Please select a valid blood group.");
        }
        if (units == null) {
            errors.add("Units required must be between 1 and 10.");
        }
        if (ValidationUtil.isBlank(hospitalName) || !ValidationUtil.maxLen(hospitalName, 150)) {
            errors.add("Hospital name is required (max 150 characters).");
        }
        if (ValidationUtil.isBlank(city) || !ValidationUtil.maxLen(city, 80)) {
            errors.add("City is required (max 80 characters).");
        }
        if (!ValidationUtil.isValidPhone(contactPhone)) {
            errors.add("Please enter a valid 10 to 15 digit contact phone number.");
        }
        if (!ValidationUtil.isValidUrgency(urgency)) {
            urgency = "NORMAL";
        }

        LocalDate reqDate = ValidationUtil.parseDate(requiredDateStr);
        if (reqDate == null) {
            errors.add("Please choose a valid required date.");
        } else if (reqDate.isBefore(LocalDate.now())) {
            errors.add("Required date cannot be in the past.");
        }
        if (!ValidationUtil.maxLen(reason, 500)) {
            errors.add("Reason/notes must not exceed 500 characters.");
        }

        Donor targetDonor = null;
        if (donorId != null) {
            targetDonor = donorDAO.findById(donorId);
            if (targetDonor == null) {
                donorId = null;
            }
        }

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
            req.setAttribute("targetDonor", targetDonor);
            req.setAttribute("defaultDate", requiredDateStr);
            req.setAttribute("activeNav", "newRequest");
            req.getRequestDispatcher("/WEB-INF/views/requests/new.jsp").forward(req, resp);
            return;
        }

        BloodRequest br = new BloodRequest();
        br.setRequesterId(currentUser.getUserId());
        br.setDonorId(donorId);
        br.setPatientName(patientName);
        br.setBloodGroup(bloodGroup);
        br.setUnitsRequired(units);
        br.setHospitalName(hospitalName);
        br.setCity(city);
        br.setContactPhone(contactPhone);
        br.setUrgency(urgency);
        br.setRequiredDate(Date.valueOf(reqDate));
        br.setReason(reason.isEmpty() ? null : reason);

        int newId = requestDAO.createRequest(br);
        CsrfUtil.setFlash(req, "success",
                "Blood request #" + newId + " submitted successfully! Track its status below.");
        resp.sendRedirect(req.getContextPath() + "/requests/track?requestId=" + newId);
    }
}
