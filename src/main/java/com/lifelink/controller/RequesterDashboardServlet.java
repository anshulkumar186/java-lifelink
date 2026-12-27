package com.lifelink.controller;

import com.lifelink.dao.BloodRequestDAO;
import com.lifelink.model.BloodRequest;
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
 * Requester dashboard displaying summary statistics and submitted blood requests.
 */
@WebServlet(urlPatterns = {"/requester/dashboard"})
public class RequesterDashboardServlet extends HttpServlet {

    private final BloodRequestDAO requestDAO = new BloodRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("currentUser");
        try {
            List<BloodRequest> requests = requestDAO.findByRequesterId(currentUser.getUserId());
            int pendingCount = 0;
            int approvedCount = 0;
            int fulfilledCount = 0;

            for (BloodRequest r : requests) {
                if ("PENDING".equalsIgnoreCase(r.getStatus())) {
                    pendingCount++;
                } else if ("APPROVED".equalsIgnoreCase(r.getStatus())) {
                    approvedCount++;
                } else if ("FULFILLED".equalsIgnoreCase(r.getStatus())) {
                    fulfilledCount++;
                }
            }

            req.setAttribute("requests", requests);
            req.setAttribute("totalCount", requests.size());
            req.setAttribute("pendingCount", pendingCount);
            req.setAttribute("approvedCount", approvedCount);
            req.setAttribute("fulfilledCount", fulfilledCount);
            req.setAttribute("activeNav", "dashboard");
            req.getRequestDispatcher("/WEB-INF/views/requester/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Error loading requester dashboard", e);
            throw new ServletException("Unable to load requester dashboard.", e);
        }
    }
}
