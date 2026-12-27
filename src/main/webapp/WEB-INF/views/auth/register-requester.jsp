<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Requester Registration - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main class="container page-section">
    <div class="card form-card" style="max-width:580px;">
        <div class="card-header">
            <div>
                <h1 style="font-size:1.55rem;font-weight:800;color:#111827;">Requester Registration</h1>
                <p class="text-muted text-small">Create an account to submit and track blood donation requests for patients.</p>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <form action="${ctx}/register/requester" method="post" data-validate="register">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <div class="form-grid">
                <div class="form-group full">
                    <label for="fullName">Full Name <span class="req">*</span></label>
                    <input id="fullName" type="text" name="fullName" class="form-control"
                           value="<c:out value='${param.fullName}'/>" required maxlength="100" placeholder="Patient relative or hospital coordinator">
                </div>

                <div class="form-group full">
                    <label for="email">Email Address <span class="req">*</span></label>
                    <input id="email" type="email" name="email" class="form-control"
                           value="<c:out value='${param.email}'/>" required maxlength="120" placeholder="you@example.com">
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number <span class="req">*</span></label>
                    <input id="phone" type="tel" name="phone" class="form-control"
                           value="<c:out value='${param.phone}'/>" required placeholder="10-digit mobile number">
                </div>

                <div class="form-group">
                    <label for="city">City <span class="req">*</span></label>
                    <input id="city" type="text" name="city" class="form-control"
                           value="<c:out value='${param.city}'/>" required maxlength="80" placeholder="e.g. Mumbai">
                </div>

                <div class="form-group">
                    <label for="password">Password <span class="req">*</span></label>
                    <input id="password" type="password" name="password" class="form-control"
                           required minlength="8" placeholder="Minimum 8 characters">
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password <span class="req">*</span></label>
                    <input id="confirmPassword" type="password" name="confirmPassword" class="form-control"
                           required minlength="8" placeholder="Re-enter password">
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-lg btn-block mt-2">Create Requester Account</button>
        </form>

        <p class="text-center text-small text-muted mt-3">
            Already have an account? <a href="${ctx}/auth/login"><strong>Sign in here</strong></a>
            &nbsp;|&nbsp;
            Want to donate? <a href="${ctx}/register/donor"><strong>Register as Donor</strong></a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
