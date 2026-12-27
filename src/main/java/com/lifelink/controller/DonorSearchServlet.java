package com.lifelink.controller;

import com.lifelink.dao.DonorDAO;
import com.lifelink.model.Donor;
import com.lifelink.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Public donor search servlet filtering live MySQL records by blood group, city, and availability.
 */
@WebServlet(urlPatterns = {"/donors/search"})
public class DonorSearchServlet extends HttpServlet {

    private final DonorDAO donorDAO = new DonorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String bloodGroup = ValidationUtil.trim(req.getParameter("bloodGroup"));
        String city = ValidationUtil.trim(req.getParameter("city"));
        String availability = ValidationUtil.trim(req.getParameter("availability"));

        if (bloodGroup.isEmpty()) {
            bloodGroup = "ALL";
        }
        if (availability.isEmpty()) {
            availability = "ALL";
        }

        List<Donor> donors = Collections.emptyList();
        List<String> cities = Collections.emptyList();
        try {
            donors = donorDAO.searchDonors(bloodGroup, city, availability);
            cities = donorDAO.getDistinctCities();
        } catch (SQLException e) {
            log("Error searching donors", e);
            req.setAttribute("errorMessage", "Unable to search donors right now. Please check database connectivity.");
        }

        req.setAttribute("donors", donors);
        req.setAttribute("cities", cities);
        req.setAttribute("bloodGroups", ValidationUtil.BLOOD_GROUPS);
        req.setAttribute("selectedBloodGroup", bloodGroup);
        req.setAttribute("selectedCity", city);
        req.setAttribute("selectedAvailability", availability);
        req.setAttribute("activeNav", "search");
        req.getRequestDispatcher("/WEB-INF/views/donors/search.jsp").forward(req, resp);
    }
}
