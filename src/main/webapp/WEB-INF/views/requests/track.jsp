<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Track Blood Requests - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main class="container page-section">
    <div class="section-header">
        <div>
            <h1 class="section-title">Track Request Status</h1>
            <p class="section-subtitle">Look up a request by its ID or review every request linked to your account.</p>
        </div>
        <a href="${ctx}/requests/new" class="btn btn-primary">+ New Blood Request</a>
    </div>

    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <!-- Search by Request ID -->
    <div class="card mb-3">
        <form action="${ctx}/requests/track" method="get" style="display:flex;gap:0.75rem;flex-wrap:wrap;align-items:end;">
            <div class="form-group" style="flex:1;min-width:220px;margin-bottom:0;">
                <label for="requestId">Lookup by Request ID</label>
                <input id="requestId" type="number" min="1" name="requestId" class="form-control"
                       value="<c:out value='${searchRequestId}'/>" placeholder="Enter numeric Request ID (e.g. 1)">
            </div>
            <button type="submit" class="btn btn-primary">Track Status</button>
            <a href="${ctx}/requests/track" class="btn btn-outline">Show All</a>
        </form>
    </div>

    <!-- Results -->
    <c:choose>
        <c:when test="${empty requests}">
            <div class="card empty-state">
                <h3>No requests to display</h3>
                <p>Submit a new blood donation request to begin tracking its status.</p>
                <a href="${ctx}/requests/new" class="btn btn-primary mt-2">Submit Request</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="card">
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
                                <th>Required Date</th>
                                <th>Assigned Donor</th>
                                <th>Status</th>
                                <th>Admin Notes</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${requests}">
                                <tr>
                                    <td><strong>#<c:out value="${r.requestId}" /></strong></td>
                                    <td>
                                        <c:out value="${r.patientName}" /><br>
                                        <span class="text-small text-muted"><c:out value="${r.contactPhone}" /></span>
                                    </td>
                                    <td><span class="blood-badge"><c:out value="${r.bloodGroup}" /></span></td>
                                    <td><c:out value="${r.unitsRequired}" /></td>
                                    <td>
                                        <c:out value="${r.hospitalName}" /><br>
                                        <span class="text-small text-muted"><c:out value="${r.city}" /></span>
                                    </td>
                                    <td><span class="badge badge-${fn:toLowerCase(r.urgency)}"><c:out value="${r.urgency}" /></span></td>
                                    <td><c:out value="${r.requiredDate}" /></td>
                                    <td><c:out value="${empty r.targetedDonorName ? 'Unassigned' : r.targetedDonorName}" /></td>
                                    <td><span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}" /></span></td>
                                    <td class="text-small"><c:out value="${empty r.adminNotes ? '-' : r.adminNotes}" /></td>
                                    <td>
                                        <c:if test="${(r.status == 'PENDING' || r.status == 'APPROVED') && r.requesterId == sessionScope.currentUser.userId}">
                                            <form action="${ctx}/requests/cancel" method="post"
                                                  data-confirm="Cancel blood request #${r.requestId}?">
                                                <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="requestId" value="${r.requestId}">
                                                <button type="submit" class="btn btn-danger btn-sm">Cancel</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
