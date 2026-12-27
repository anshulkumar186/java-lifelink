<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${not empty sessionScope.flashMessage}">
    <div class="alert alert-${empty sessionScope.flashType ? 'info' : sessionScope.flashType}" data-autohide="true" role="alert">
        <span><c:out value="${sessionScope.flashMessage}" /></span>
        <button type="button" class="alert-close" aria-label="Dismiss">&times;</button>
    </div>
    <c:remove var="flashMessage" scope="session" />
    <c:remove var="flashType" scope="session" />
</c:if>
<c:if test="${not empty requestScope.errorMessage}">
    <div class="alert alert-error" role="alert">
        <span><c:out value="${requestScope.errorMessage}" /></span>
        <button type="button" class="alert-close" aria-label="Dismiss">&times;</button>
    </div>
</c:if>
<c:if test="${not empty requestScope.errors}">
    <div class="alert alert-error" role="alert">
        <div>
            <strong>Please fix the following:</strong>
            <ul style="margin-left:1.2rem;margin-top:0.3rem;">
                <c:forEach var="err" items="${requestScope.errors}">
                    <li><c:out value="${err}" /></li>
                </c:forEach>
            </ul>
        </div>
        <button type="button" class="alert-close" aria-label="Dismiss">&times;</button>
    </div>
</c:if>
