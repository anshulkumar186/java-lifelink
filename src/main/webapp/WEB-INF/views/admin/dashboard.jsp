<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Admin Dashboard - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Administrator Console</h1>
            <p>Real-time system overview, donor management, blood requests, and donation records.</p>
        </div>
        <div class="btn-group">
            <a href="${ctx}/admin/requests" class="btn btn-white btn-sm">Review Requests (<c:out value="${stats.pendingRequests}" />)</a>
            <a href="${ctx}/admin/donations" class="btn btn-outline-white btn-sm">Log Donation</a>
        </div>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <div class="subnav">
        <a href="${ctx}/admin/dashboard" class="active">Overview</a>
        <a href="${ctx}/admin/donors">Manage Donors</a>
        <a href="${ctx}/admin/requests">Manage Requests</a>
        <a href="${ctx}/admin/donations">Donation History</a>
    </div>

    <!-- KPI Cards -->
    <div class="stats-grid mb-3">
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Total Donors</div>
                <div class="stat-value"><c:out value="${stats.totalDonors}" /></div>
                <div class="text-small text-muted"><c:out value="${stats.availableDonors}" /> available</div>
            </div>
            <div class="stat-icon">&#128101;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Pending Requests</div>
                <div class="stat-value" style="color:var(--warning);"><c:out value="${stats.pendingRequests}" /></div>
                <div class="text-small text-muted"><c:out value="${stats.approvedRequests}" /> approved</div>
            </div>
            <div class="stat-icon amber">&#9203;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Fulfilled Requests</div>
                <div class="stat-value" style="color:var(--success);"><c:out value="${stats.fulfilledRequests}" /></div>
                <div class="text-small text-muted">of <c:out value="${stats.totalRequests}" /> total</div>
            </div>
            <div class="stat-icon green">&#10004;</div>
        </div>
        <div class="stat-card flat">
            <div>
                <div class="stat-label">Units Collected</div>
                <div class="stat-value"><c:out value="${stats.totalUnitsDonated}" /></div>
                <div class="text-small text-muted"><c:out value="${stats.totalDonations}" /> donations</div>
            </div>
            <div class="stat-icon blue">&#129656;</div>
        </div>
    </div>

    <div class="grid-2 mb-3">
        <!-- Blood Group Availability Bars -->
        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Available Donors by Blood Group</h2>
                <a href="${ctx}/admin/donors" class="btn btn-outline btn-sm">Manage</a>
            </div>
            <c:set var="maxCount" value="1" />
            <c:forEach var="entry" items="${stats.bloodGroupCounts}">
                <c:if test="${entry.value > maxCount}">
                    <c:set var="maxCount" value="${entry.value}" />
                </c:if>
            </c:forEach>
            <c:forEach var="entry" items="${stats.bloodGroupCounts}">
                <c:set var="pct" value="${(entry.value * 100) / maxCount}" />
                <div class="bar-row">
                    <span class="blood-badge"><c:out value="${entry.key}" /></span>
                    <div class="bar-track">
                        <div class="bar-fill" style="width:${pct}%;"></div>
                    </div>
                    <strong style="text-align:right;"><c:out value="${entry.value}" /></strong>
                </div>
            </c:forEach>
        </div>

        <!-- Recent Donations -->
        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Recent Donations</h2>
                <a href="${ctx}/admin/donations" class="btn btn-outline btn-sm">View All</a>
            </div>
            <c:choose>
                <c:when test="${empty recentDonations}">
                    <p class="text-muted">No donations logged yet.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>Donor</th>
                                    <th>Group</th>
                                    <th>Units</th>
                                    <th>Date</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="dn" items="${recentDonations}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${dn.donorName}" /></strong><br>
                                            <span class="text-small text-muted"><c:out value="${dn.city}" /></span>
                                        </td>
                                        <td><span class="blood-badge"><c:out value="${dn.bloodGroup}" /></span></td>
                                        <td><c:out value="${dn.unitsDonated}" /></td>
                                        <td><c:out value="${dn.donationDate}" /></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <!-- Urgent Active Requests -->
    <div class="card">
        <div class="card-header">
            <h2 class="card-title">Priority Blood Requests</h2>
            <a href="${ctx}/admin/requests" class="btn btn-primary btn-sm">Manage All Requests &rarr;</a>
        </div>
        <c:choose>
            <c:when test="${empty urgentRequests}">
                <p class="text-muted">No pending or approved blood requests right now.</p>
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
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${urgentRequests}">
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
