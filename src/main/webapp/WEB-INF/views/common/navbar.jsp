<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<header class="navbar" id="siteNavbar">
    <div class="container nav-inner">
        <a href="${ctx}/home" class="brand">
            <span class="brand-mark" aria-hidden="true">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 2.2C12 2.2 5 10.1 5 14.8C5 18.8 8.1 22 12 22C15.9 22 19 18.8 19 14.8C19 10.1 12 2.2 12 2.2Z"/>
                </svg>
            </span>
            <span>Life<span class="accent">Link</span></span>
        </a>

        <button class="nav-toggle" id="navToggle" type="button" aria-label="Toggle navigation" aria-expanded="false">
            &#9776;
        </button>

        <ul class="nav-links">
            <li><a href="${ctx}/home" class="${activeNav == 'home' ? 'active' : ''}">Home</a></li>
            <li><a href="${ctx}/donors/search" class="${activeNav == 'search' ? 'active' : ''}">Find Donors</a></li>
            <c:if test="${not empty sessionScope.currentUser}">
                <li><a href="${ctx}/requests/new" class="${activeNav == 'newRequest' ? 'active' : ''}">Request Blood</a></li>
                <li><a href="${ctx}/requests/track" class="${activeNav == 'track' ? 'active' : ''}">Track Requests</a></li>
                <c:if test="${sessionScope.currentUser.role == 'DONOR'}">
                    <li><a href="${ctx}/donor/dashboard" class="${activeNav == 'dashboard' ? 'active' : ''}">Donor Portal</a></li>
                </c:if>
                <c:if test="${sessionScope.currentUser.role == 'REQUESTER'}">
                    <li><a href="${ctx}/requester/dashboard" class="${activeNav == 'dashboard' ? 'active' : ''}">My Dashboard</a></li>
                </c:if>
                <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
                    <li><a href="${ctx}/admin/dashboard" class="${activeNav == 'dashboard' ? 'active' : ''}">Admin Panel</a></li>
                </c:if>
            </c:if>
        </ul>

        <div class="nav-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <span class="user-pill">
                        <c:out value="${sessionScope.currentUser.fullName}" />
                        &middot;
                        <c:out value="${sessionScope.currentUser.role}" />
                    </span>
                    <form action="${ctx}/auth/logout" method="post" style="display:inline;">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                        <button type="submit" class="btn btn-outline btn-sm">Logout</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/auth/login" class="btn btn-outline btn-sm">Login</a>
                    <a href="${ctx}/register/donor" class="btn btn-primary btn-sm">Become a Donor</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
