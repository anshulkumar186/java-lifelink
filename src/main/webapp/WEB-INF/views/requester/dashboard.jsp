<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Requester Dashboard - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Welcome, <c:out value="${sessionScope.currentUser.fullName}" /></h1>
            <p>Manage and track your blood donation requests in real time &middot; <c:out value="${sessionScope.currentUser.city}" /></p>
        </div>
        <div class="btn-group">
            <a href="${ctx}/requests/new" class="btn btn-white btn-sm">+ New Blood Request</a>
            <a href="${ctx}/donors/search" class="btn btn-outline-white btn-sm">Find Donors</a>
        </div>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <div class="stats-grid mb-3">
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Total Requests</div>
                <div class="stat-value"><c:out value="${totalCount}" /></div>
            </div>
            <div class="stat-icon">&#128203;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Pending Review</div>
                <div class="stat-value"><c:out value="${pendingCount}" /></div>
            </div>
            <div class="stat-icon amber">&#9203;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Approved</div>
                <div class="stat-value"><c:out value="${approvedCount}" /></div>
            </div>
            <div class="stat-icon blue">&#128226;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Fulfilled</div>
                <div class="stat-value"><c:out value="${fulfilledCount}" /></div>
            </div>
            <div class="stat-icon green">&#10004;</div>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h2 class="card-title">My Blood Requests</h2>
            <a href="${ctx}/requests/track" class="btn btn-outline btn-sm">Search by Request ID</a>
        </div>
        <c:choose>
            <c:when test="${empty requests}">
                <div class="empty-state">
                    <h3>You haven&rsquo;t submitted any requests yet</h3>
                    <p>Search available donors or submit a new blood request right away.</p>
                    <div class="btn-group mt-2" style="justify-content:center;">
                        <a href="${ctx}/donors/search" class="btn btn-outline">Search Donors</a>
                        <a href="${ctx}/requests/new" class="btn btn-primary">Submit Blood Request</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Req #</th>
                                <th>Patient</th>
                                <th>Group</th>
                                <th>Units</th>
                                <th>Hospital &amp; City</th>
                                <th>Urgency</th>
                                <th>Required By</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${requests}">
                                <tr>
                                    <td><strong>#<c:out value="${r.requestId}" /></strong></td>
                                    <td><c:out value="${r.patientName}" /></td>
                                    <td><span class="blood-badge"><c:out value="${r.bloodGroup}" /></span></td>
                                    <td><c:out value="${r.unitsRequired}" /></td>
                                    <td>
                                        <c:out value="${r.hospitalName}" /><br>
                                        <span class="text-small text-muted"><c:out value="${r.city}" /></span>
                                    </td>
                                    <td><span class="badge badge-${fn:toLowerCase(r.urgency)}"><c:out value="${r.urgency}" /></span></td>
                                    <td><c:out value="${r.requiredDate}" /></td>
                                    <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}" /></span></td>
                                    <td>
                                        <div class="inline-actions">
                                            <a href="${ctx}/requests/track?requestId=${r.requestId}" class="btn btn-outline btn-sm">Track</a>
                                            <c:if test="${r.status == 'PENDING' || r.status == 'APPROVED'}">
                                                <form action="${ctx}/requests/cancel" method="post"
                                                      data-confirm="Cancel blood request #${r.requestId}?">
                                                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="requestId" value="${r.requestId}">
                                                    <button type="submit" class="btn btn-danger btn-sm">Cancel</button>
                                                </form>
                                            </c:if>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
