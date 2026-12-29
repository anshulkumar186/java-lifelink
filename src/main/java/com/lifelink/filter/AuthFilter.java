package com.lifelink.filter;

import com.lifelink.dao.UserDAO;
import com.lifelink.model.User;
import com.lifelink.util.CsrfUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Enforces session authentication and Role-Based Access Control (RBAC)
 * across /donor/*, /requester/*, /requests/*, and /admin/* routes.
 */
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();
        String path = uri.substring(contextPath.length());

        HttpSession session = req.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            CsrfUtil.setFlash(req, "warning", "Please sign in to access this page.");
            res.sendRedirect(contextPath + "/auth/login");
            return;
        }

        // Reload the account so deactivation or deletion takes effect on the next request, not the next login
        try {
            currentUser = userDAO.findById(currentUser.getUserId());
        } catch (SQLException e) {
            throw new ServletException("Unable to verify the signed-in account.", e);
        }

        if (currentUser == null || !currentUser.isActive()) {
            session.invalidate();
            CsrfUtil.setFlash(req, "error", "Your account has been deactivated. Contact administrator.");
            res.sendRedirect(contextPath + "/auth/login");
            return;
        }

        currentUser.setPasswordHash(null);
        session.setAttribute("currentUser", currentUser);

        // Ensure CSRF token is present for every authenticated session
        CsrfUtil.getOrCreateToken(session);

        if (path.startsWith("/admin/") && !currentUser.isAdmin()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
            return;
        }

        if (path.startsWith("/donor/") && !currentUser.isDonor()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Donor account required.");
            return;
        }

        if (path.startsWith("/requester/") && !currentUser.isRequester()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Requester account required.");
            return;
        }

        chain.doFilter(request, response);
    }
}
