<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Donor Dashboard - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Welcome, <c:out value="${donor.fullName}" /></h1>
            <p>Blood Group: <strong><c:out value="${donor.bloodGroup}" /></strong> &middot; <c:out value="${donor.city}" /></p>
        </div>
        <div class="btn-group">
            <form action="${ctx}/donor/profile" method="post">
                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                <input type="hidden" name="action" value="toggleAvailability">
                <button type="submit" class="btn btn-white btn-sm">
                    <c:choose>
                        <c:when test="${donor.available}">Mark as Unavailable</c:when>
                        <c:otherwise>Mark as Available</c:otherwise>
                    </c:choose>
                </button>
            </form>
            <a href="${ctx}/donor/profile" class="btn btn-outline-white btn-sm">Edit Profile</a>
        </div>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <div class="subnav">
        <a href="${ctx}/donor/dashboard" class="active">Dashboard</a>
        <a href="${ctx}/donor/profile">My Profile</a>
        <a href="${ctx}/donor/history">Donation History</a>
        <a href="${ctx}/donors/search">Find Donors</a>
        <a href="${ctx}/requests/new">Request Blood</a>
    </div>

    <!-- Stats Cards -->
    <div class="stats-grid mb-3">
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Blood Group</div>
                <div class="stat-value" style="color:var(--primary);"><c:out value="${donor.bloodGroup}" /></div>
            </div>
            <div class="stat-icon">&#129656;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Availability</div>
                <div class="stat-value" style="font-size:1.3rem;">
                    <span class="badge badge-${fn:toLowerCase(donor.availabilityStatus)}">
                        <c:out value="${donor.availabilityStatus}" />
                    </span>
                </div>
            </div>
            <div class="stat-icon green">&#10004;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Total Donations</div>
                <div class="stat-value"><c:out value="${donor.totalDonations}" /></div>
            </div>
            <div class="stat-icon blue">&#10084;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Next Eligible</div>
                <div class="stat-value" style="font-size:1.2rem;">
                    <c:out value="${donor.nextEligibleDate}" />
                </div>
            </div>
            <div class="stat-icon amber">&#128197;</div>
        </div>
    </div>

    <!-- Matching Blood Requests -->
    <div class="card mb-3">
        <div class="card-header">
            <div>
                <h2 class="card-title">Active Requests Matching Your Blood Group (<c:out value="${donor.bloodGroup}" />)</h2>
                <p class="text-muted text-small">Requests directed to you or needing your blood type appear first.</p>
            </div>
        </div>
        <c:choose>
            <c:when test="${empty matchingRequests}">
                <div class="empty-state">
                    <h3>No active requests for <c:out value="${donor.bloodGroup}" /> right now</h3>
                    <p>Thank you for staying registered. You will see urgent matches here whenever a request is submitted.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Req #</th>
                                <th>Patient</th>
                                <th>Hospital &amp; City</th>
                                <th>Units</th>
                                <th>Urgency</th>
                                <th>Required By</th>
                                <th>Status</th>
                                <th>Contact</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${matchingRequests}">
                                <tr>
                                    <td><strong>#<c:out value="${r.requestId}" /></strong></td>
                                    <td>
                                        <c:out value="${r.patientName}" />
                                        <c:if test="${r.donorId == donor.donorId}">
                                            <br><span class="badge badge-critical" style="font-size:0.65rem;">Directed to You</span>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:out value="${r.hospitalName}" /><br>
                                        <span class="text-small text-muted"><c:out value="${r.city}" /></span>
                                    </td>
                                    <td><c:out value="${r.unitsRequired}" /> unit(s)</td>
                                    <td><span class="badge badge-${fn:toLowerCase(r.urgency)}"><c:out value="${r.urgency}" /></span></td>
                                    <td><c:out value="${r.requiredDate}" /></td>
                                    <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}" /></span></td>
                                    <td><c:out value="${r.contactPhone}" /></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Recent Donations Preview -->
    <div class="card">
        <div class="card-header">
            <h2 class="card-title">Recent Donations</h2>
            <a href="${ctx}/donor/history" class="btn btn-outline btn-sm">View Full History &rarr;</a>
        </div>
        <c:choose>
            <c:when test="${empty recentDonations}">
                <p class="text-muted">No completed donations logged yet. Once an admin records your donation, it will appear here automatically.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Hospital</th>
                                <th>City</th>
                                <th>Units</th>
                                <th>Remarks</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="dn" items="${recentDonations}" end="4">
                                <tr>
                                    <td><c:out value="${dn.donationDate}" /></td>
                                    <td><c:out value="${dn.hospitalName}" /></td>
                                    <td><c:out value="${dn.city}" /></td>
                                    <td><strong><c:out value="${dn.unitsDonated}" /></strong></td>
                                    <td><c:out value="${empty dn.remarks ? '-' : dn.remarks}" /></td>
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
