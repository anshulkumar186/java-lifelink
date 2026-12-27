<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Sign In - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main class="container page-section">
    <div class="card auth-card">
        <div class="text-center mb-3">
            <h1 style="font-size:1.6rem;font-weight:800;color:#111827;">Sign In to LifeLink</h1>
            <p class="text-muted text-small mt-1">
                Access your Donor, Requester, or Administrator dashboard.
            </p>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <form action="${ctx}/auth/login" method="post" autocomplete="on">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <div class="form-group">
                <label for="email">Email Address <span class="req">*</span></label>
                <input id="email" type="email" name="email" class="form-control"
                       value="<c:out value='${emailValue}'/>" required placeholder="you@example.com">
            </div>

            <div class="form-group">
                <label for="password">Password <span class="req">*</span></label>
                <input id="password" type="password" name="password" class="form-control"
                       required placeholder="Enter your password">
            </div>

            <button type="submit" class="btn btn-primary btn-block btn-lg mt-2">Sign In</button>
        </form>

        <div class="text-center text-small text-muted mt-3">
            New to LifeLink?
            <div class="btn-group mt-1" style="justify-content:center;">
                <a href="${ctx}/register/donor" class="btn btn-outline btn-sm">Register as Donor</a>
                <a href="${ctx}/register/requester" class="btn btn-outline btn-sm">Register as Requester</a>
            </div>
        </div>

        <div class="demo-box">
            <strong>Demo Accounts (after importing <code>seed.sql</code>):</strong><br>
            Admin: <code>admin@lifelink.org</code> / <code>Admin@123</code><br>
            Donor: <code>aarav.sharma@example.com</code> / <code>Donor@123</code><br>
            Requester: <code>rohit.kapoor@example.com</code> / <code>Requester@123</code>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
