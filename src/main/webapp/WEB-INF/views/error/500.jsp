<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Server Error - LifeLink" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />
<main class="container page-section">
    <div class="error-card card">
        <div class="error-code">500</div>
        <h1>Something Went Wrong</h1>
        <p>An unexpected server or database error occurred. Please check that MySQL is running and try again.</p>
        <div class="btn-group">
            <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">Return Home</a>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
