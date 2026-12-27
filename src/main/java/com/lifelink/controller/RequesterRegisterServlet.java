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
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Registers a new Requester account (patients, relatives, or hospital coordinators).
 */
@WebServlet(urlPatterns = {"/register/requester"})
public class RequesterRegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CsrfUtil.getOrCreateToken(req.getSession(true));
        req.getRequestDispatcher("/WEB-INF/views/auth/register-requester.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("errorMessage", "Invalid or expired form session. Please try again.");
            CsrfUtil.getOrCreateToken(req.getSession(true));
            req.getRequestDispatcher("/WEB-INF/views/auth/register-requester.jsp").forward(req, resp);
            return;
        }

        String fullName = ValidationUtil.trim(req.getParameter("fullName"));
        String email = ValidationUtil.trim(req.getParameter("email"));
        String phone = ValidationUtil.normalizePhone(req.getParameter("phone"));
        String city = ValidationUtil.trim(req.getParameter("city"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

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

        try {
            if (errors.isEmpty() && userDAO.emailExists(email)) {
                errors.add("An account with this email address already exists.");
            }

            if (!errors.isEmpty()) {
                req.setAttribute("errors", errors);
                req.getRequestDispatcher("/WEB-INF/views/auth/register-requester.jsp").forward(req, resp);
                return;
            }

            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setPhone(phone);
            user.setCity(city);

            userDAO.createRequester(user);
            CsrfUtil.setFlash(req, "success",
                    "Requester account created! Sign in to submit and track blood requests.");
            resp.sendRedirect(req.getContextPath() + "/auth/login?role=REQUESTER");
        } catch (SQLException e) {
            log("Error registering requester", e);
            req.setAttribute("errorMessage", "Unable to complete registration due to a database error.");
            req.getRequestDispatcher("/WEB-INF/views/auth/register-requester.jsp").forward(req, resp);
        }
    }
}
