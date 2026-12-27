package com.lifelink.controller;

import com.lifelink.dao.UserDAO;
import com.lifelink.model.User;
import com.lifelink.util.CsrfUtil;
import com.lifelink.util.PasswordUtil;
import com.lifelink.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles unified login and logout for Admin, Donor, and Requester accounts.
 */
@WebServlet(urlPatterns = {"/auth/login", "/auth/logout"})
public class AuthServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/auth/logout".equals(path)) {
            performLogout(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            resp.sendRedirect(req.getContextPath() + dashboardPathFor(currentUser));
            return;
        }

        CsrfUtil.getOrCreateToken(session);
        req.setAttribute("selectedRole", ValidationUtil.trim(req.getParameter("role")));
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/auth/logout".equals(path)) {
            if (CsrfUtil.isValid(req)) {
                performLogout(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/home");
            }
            return;
        }

        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("errorMessage", "Invalid or expired form session. Please try again.");
            CsrfUtil.getOrCreateToken(req.getSession(true));
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        String email = ValidationUtil.trim(req.getParameter("email"));
        String password = req.getParameter("password");

        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            req.setAttribute("errorMessage", "Please enter both email address and password.");
            req.setAttribute("emailValue", email);
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
            return;
        }

        try {
            User user = userDAO.findByEmail(email);
            if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                req.setAttribute("errorMessage", "Invalid email address or password.");
                req.setAttribute("emailValue", email);
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }

            if (!user.isActive()) {
                req.setAttribute("errorMessage", "Your account is currently deactivated. Please contact Admin.");
                req.setAttribute("emailValue", email);
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
                return;
            }

            // Defend against session fixation: invalidate old session and create a fresh one
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setMaxInactiveInterval(30 * 60);

            // Clear password hash before storing user object in session memory
            user.setPasswordHash(null);
            newSession.setAttribute("currentUser", user);
            CsrfUtil.getOrCreateToken(newSession);
            CsrfUtil.setFlash(req, "success", "Welcome back, " + user.getFullName() + "!");

            resp.sendRedirect(req.getContextPath() + dashboardPathFor(user));
        } catch (SQLException e) {
            log("Database error during login", e);
            req.setAttribute("errorMessage", "Database connection error. Please try again shortly.");
            req.setAttribute("emailValue", email);
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    private void performLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        CsrfUtil.setFlash(req, "info", "You have been signed out safely.");
        resp.sendRedirect(req.getContextPath() + "/auth/login");
    }

    private String dashboardPathFor(User user) {
        if (user.isAdmin()) {
            return "/admin/dashboard";
        }
        if (user.isDonor()) {
            return "/donor/dashboard";
        }
        return "/requester/dashboard";
    }
}
