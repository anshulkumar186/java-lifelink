<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Donation History - Admin - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Donation History</h1>
            <p>Complete ledger of all recorded donations &middot; Total Units: <strong><c:out value="${totalUnits}" /></strong></p>
        </div>
        <div class="btn-group no-print">
            <button type="button" class="btn btn-white btn-sm" onclick="openModal('logDonationModal')">+ Record Donation</button>
            <button type="button" class="btn btn-outline-white btn-sm" onclick="window.print()">Print Report</button>
        </div>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <div class="subnav no-print">
        <a href="${ctx}/admin/dashboard">Overview</a>
        <a href="${ctx}/admin/donors">Manage Donors</a>
        <a href="${ctx}/admin/requests">Manage Requests</a>
        <a href="${ctx}/admin/donations" class="active">Donation History</a>
    </div>

    <div class="card mb-3 no-print">
        <form action="${ctx}/admin/donations" method="get" class="filter-bar" style="grid-template-columns:1fr 1.5fr 1fr;">
            <div class="form-group">
                <label for="bloodGroup">Blood Group</label>
                <select id="bloodGroup" name="bloodGroup" class="form-control">
                    <option value="ALL" ${selectedBloodGroup == 'ALL' ? 'selected' : ''}>All Groups</option>
                    <c:forEach var="bg" items="${bloodGroups}">
                        <option value="<c:out value='${bg}'/>" ${selectedBloodGroup == bg ? 'selected' : ''}>
                            <c:out value="${bg}" />
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="q">Donor Name or City</label>
                <input id="q" type="text" name="q" class="form-control" value="<c:out value='${searchQuery}'/>" placeholder="Search donor or city...">
            </div>
            <div class="btn-group">
                <button type="submit" class="btn btn-primary" style="flex:1;">Filter</button>
                <a href="${ctx}/admin/donations" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Date</th>
                        <th>Donor</th>
                        <th>Group</th>
                        <th>Units</th>
                        <th>Hospital &amp; City</th>
                        <th>Request</th>
                        <th>Remarks</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="dn" items="${donations}">
                        <tr>
                            <td><strong>#<c:out value="${dn.donationId}" /></strong></td>
                            <td><c:out value="${dn.donationDate}" /></td>
                            <td>
                                <strong><c:out value="${dn.donorName}" /></strong><br>
                                <span class="text-small text-muted"><c:out value="${dn.donorPhone}" /></span>
                            </td>
                            <td><span class="blood-badge"><c:out value="${dn.bloodGroup}" /></span></td>
                            <td><strong><c:out value="${dn.unitsDonated}" /></strong></td>
                            <td>
                                <c:out value="${dn.hospitalName}" /><br>
                                <span class="text-small text-muted"><c:out value="${dn.city}" /></span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty dn.requestId}">
                                        Req #<c:out value="${dn.requestId}" />
                                        <c:if test="${not empty dn.patientName}">
                                            <br><span class="text-small text-muted"><c:out value="${dn.patientName}" /></span>
                                        </c:if>
                                    </c:when>
                                    <c:otherwise><span class="badge badge-info">Voluntary</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-small"><c:out value="${empty dn.remarks ? '-' : dn.remarks}" /></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty donations}">
                        <tr><td colspan="8" class="text-center text-muted" style="padding:2rem;">No donations found.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</main>

<!-- Record Voluntary Donation Modal -->
<div class="modal-backdrop" id="logDonationModal" role="dialog" aria-modal="true" aria-labelledby="logDonationTitle">
    <div class="modal">
        <div class="card-header">
            <h2 class="card-title" id="logDonationTitle">Record New Donation</h2>
            <button type="button" class="alert-close" onclick="closeModal('logDonationModal')">&times;</button>
        </div>
        <form action="${ctx}/admin/donations" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <div class="form-group">
                <label for="donorId">Donor <span class="req">*</span></label>
                <select id="donorId" name="donorId" class="form-control" required>
                    <option value="">-- Select Donor --</option>
                    <c:forEach var="d" items="${donors}">
                        <option value="${d.donorId}">
                            <c:out value="${d.fullName}" /> (<c:out value="${d.bloodGroup}" /> - <c:out value="${d.city}" />)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-grid">
                <div class="form-group">
                    <label for="unitsDonated">Units (1&ndash;5) <span class="req">*</span></label>
                    <input id="unitsDonated" type="number" name="unitsDonated" min="1" max="5" value="1" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="donationDate">Date <span class="req">*</span></label>
                    <input id="donationDate" type="date" name="donationDate" value="${today}" class="form-control" required>
                </div>
            </div>

            <div class="form-group">
                <label for="hospitalName">Hospital / Blood Bank <span class="req">*</span></label>
                <input id="hospitalName" type="text" name="hospitalName" class="form-control" required maxlength="150" placeholder="e.g. Red Cross Blood Bank">
            </div>

            <div class="form-group">
                <label for="city">City <span class="req">*</span></label>
                <input id="city" type="text" name="city" class="form-control" required maxlength="80" placeholder="e.g. Delhi">
            </div>

            <div class="form-group">
                <label for="remarks">Remarks</label>
                <input id="remarks" type="text" name="remarks" class="form-control" maxlength="300" placeholder="Optional notes">
            </div>

            <div class="btn-group mt-2">
                <button type="submit" class="btn btn-primary" style="flex:1;">Save Donation</button>
                <button type="button" class="btn btn-outline" onclick="closeModal('logDonationModal')">Cancel</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
