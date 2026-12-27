<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Access Denied - LifeLink" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<main class="container page-section">
    <div class="error-card card">
        <div class="error-code">403</div>
        <h1>Access Denied</h1>
        <p>You do not have permission to view this page with your current account role.</p>
        <div class="btn-group">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Back to Home</a>
            <a href="${pageContext.request.contextPath}/auth/login" class="btn btn-outline">Switch Account</a>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
