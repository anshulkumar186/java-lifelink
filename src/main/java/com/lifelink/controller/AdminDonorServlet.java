package com.lifelink.controller;

import com.lifelink.dao.DonorDAO;
import com.lifelink.dao.UserDAO;
import com.lifelink.model.Donor;
import com.lifelink.util.CsrfUtil;
import com.lifelink.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin controller to filter, toggle availability/active status, and remove donors.
 */
@WebServlet(urlPatterns = {"/admin/donors"})
public class AdminDonorServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String bloodGroup = ValidationUtil.trim(req.getParameter("bloodGroup"));
        String query = ValidationUtil.trim(req.getParameter("q"));
        String availability = ValidationUtil.trim(req.getParameter("availability"));

        if (bloodGroup.isEmpty()) bloodGroup = "ALL";
        if (availability.isEmpty()) availability = "ALL";

        try {
            List<Donor> donors = donorDAO.findAllForAdmin(bloodGroup, query, availability);
            req.setAttribute("donors", donors);
            req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
            req.setAttribute("selectedBloodGroup", bloodGroup);
            req.setAttribute("selectedAvailability", availability);
            req.setAttribute("searchQuery", query);
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/admin/donors.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading admin donors list", e);
            throw new ServletException("Unable to load donors list.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            CsrfUtil.setFlash(req, "error", "Invalid session token. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/admin/donors");
            return;
        }

        String action = ValidationUtil.trim(req.getParameter("action"));
        Integer donorId = ValidationUtil.parsePositiveInt(req.getParameter("donorId"));

        try {
            if ("toggleAvailability".equals(action) && donorId != null) {
                Donor d = donorDAO.findById(donorId);
                if (d != null) {
                    String next = d.isAvailable() ? "UNAVAILABLE" : "AVAILABLE";
                    donorDAO.updateAvailability(donorId, next);
                    CsrfUtil.setFlash(req, "success", d.getFullName() + " marked as " + next + ".");
                }
            } else if ("toggleActive".equals(action) && donorId != null) {
                Donor d = donorDAO.findById(donorId);
                if (d != null) {
                    boolean next = !d.isUserActive();
                    userDAO.setActiveStatus(d.getUserId(), next);
                    CsrfUtil.setFlash(req, "success",
                            d.getFullName() + " account " + (next ? "activated." : "deactivated."));
                }
            } else if ("delete".equals(action) && donorId != null) {
                Donor d = donorDAO.findById(donorId);
                if (d != null && userDAO.deleteById(d.getUserId())) {
                    CsrfUtil.setFlash(req, "success", "Donor " + d.getFullName() + " removed successfully.");
                } else {
                    CsrfUtil.setFlash(req, "error", "Could not delete donor.");
                }
            } else {
                CsrfUtil.setFlash(req, "error", "Invalid action requested.");
            }
        } catch (SQLException e) {
            log("Error performing admin donor action: " + action, e);
            CsrfUtil.setFlash(req, "error", "Database error while updating donor.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/donors");
    }
}
