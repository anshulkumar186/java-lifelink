<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Manage Blood Requests - Admin - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Manage Blood Requests</h1>
            <p>Approve, reject, or fulfill requests and log the matching donation transaction automatically.</p>
        </div>
        <span class="user-pill" style="background:rgba(255,255,255,0.2);border-color:rgba(255,255,255,0.4);color:#fff;">
            <c:out value="${fn:length(requests)}" /> request(s)
        </span>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <div class="subnav">
        <a href="${ctx}/admin/dashboard">Overview</a>
        <a href="${ctx}/admin/donors">Manage Donors</a>
        <a href="${ctx}/admin/requests" class="active">Manage Requests</a>
        <a href="${ctx}/admin/donations">Donation History</a>
    </div>

    <div class="card mb-3">
        <form action="${ctx}/admin/requests" method="get" class="filter-bar">
            <div class="form-group">
                <label for="status">Status</label>
                <select id="status" name="status" class="form-control">
                    <option value="ALL" ${selectedStatus == 'ALL' ? 'selected' : ''}>All Statuses</option>
                    <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Pending</option>
                    <option value="APPROVED" ${selectedStatus == 'APPROVED' ? 'selected' : ''}>Approved</option>
                    <option value="FULFILLED" ${selectedStatus == 'FULFILLED' ? 'selected' : ''}>Fulfilled</option>
                    <option value="REJECTED" ${selectedStatus == 'REJECTED' ? 'selected' : ''}>Rejected</option>
                    <option value="CANCELLED" ${selectedStatus == 'CANCELLED' ? 'selected' : ''}>Cancelled</option>
                </select>
            </div>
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
                <label for="urgency">Urgency</label>
                <select id="urgency" name="urgency" class="form-control">
                    <option value="ALL" ${selectedUrgency == 'ALL' ? 'selected' : ''}>All</option>
                    <option value="CRITICAL" ${selectedUrgency == 'CRITICAL' ? 'selected' : ''}>Critical</option>
                    <option value="URGENT" ${selectedUrgency == 'URGENT' ? 'selected' : ''}>Urgent</option>
                    <option value="NORMAL" ${selectedUrgency == 'NORMAL' ? 'selected' : ''}>Normal</option>
                </select>
            </div>
            <div class="btn-group">
                <button type="submit" class="btn btn-primary" style="flex:1;">Filter</button>
                <a href="${ctx}/admin/requests" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>Req #</th>
                        <th>Patient &amp; Requester</th>
                        <th>Group</th>
                        <th>Units</th>
                        <th>Hospital &amp; City</th>
                        <th>Urgency</th>
                        <th>Required</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="r" items="${requests}">
                        <tr>
                            <td><strong>#<c:out value="${r.requestId}" /></strong></td>
                            <td>
                                <strong><c:out value="${r.patientName}" /></strong><br>
                                <span class="text-small text-muted">By: <c:out value="${r.requesterName}" /> &middot; <c:out value="${r.contactPhone}" /></span>
                            </td>
                            <td><span class="blood-badge"><c:out value="${r.bloodGroup}" /></span></td>
                            <td><c:out value="${r.unitsRequired}" /></td>
                            <td>
                                <c:out value="${r.hospitalName}" /><br>
                                <span class="text-small text-muted"><c:out value="${r.city}" /></span>
                            </td>
                            <td><span class="badge badge-${fn:toLowerCase(r.urgency)}"><c:out value="${r.urgency}" /></span></td>
                            <td><c:out value="${r.requiredDate}" /></td>
                            <td>
                                <span class="badge badge-${fn:toLowerCase(r.status)}"><c:out value="${r.status}" /></span>
                                <c:if test="${not empty r.targetedDonorName}">
                                    <br><span class="text-small text-muted"><c:out value="${r.targetedDonorName}" /></span>
                                </c:if>
                            </td>
                            <td>
                                <div class="inline-actions">
                                    <c:if test="${r.status == 'PENDING'}">
                                        <form action="${ctx}/admin/requests" method="post">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="approve">
                                            <input type="hidden" name="requestId" value="${r.requestId}">
                                            <button type="submit" class="btn btn-outline btn-sm">Approve</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${r.status == 'PENDING' || r.status == 'APPROVED'}">
                                        <button type="button" class="btn btn-success btn-sm js-fulfill-btn"
                                                data-request-id="${r.requestId}"
                                                data-blood-group="<c:out value='${r.bloodGroup}'/>"
                                                data-patient="<c:out value='${r.patientName}'/>"
                                                data-units="${r.unitsRequired}"
                                                data-donor-id="${empty r.donorId ? '' : r.donorId}">
                                            Fulfill
                                        </button>
                                        <form action="${ctx}/admin/requests" method="post"
                                              data-confirm="Reject request #${r.requestId}?">
                                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="reject">
                                            <input type="hidden" name="requestId" value="${r.requestId}">
                                            <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${r.status == 'FULFILLED' || r.status == 'REJECTED' || r.status == 'CANCELLED'}">
                                        <span class="text-small text-muted">Closed</span>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty requests}">
                        <tr><td colspan="9" class="text-center text-muted" style="padding:2rem;">No blood requests match your filter.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</main>

<!-- Fulfill Request Modal -->
<div class="modal-backdrop" id="fulfillModal" role="dialog" aria-modal="true" aria-labelledby="fulfillModalTitle">
    <div class="modal">
        <div class="card-header">
            <h2 class="card-title" id="fulfillModalTitle">Fulfill Request &amp; Log Donation</h2>
            <button type="button" class="alert-close" onclick="closeModal('fulfillModal')">&times;</button>
        </div>
        <p class="text-small text-muted mb-2">
            Patient: <strong id="fulfillPatientLabel">-</strong><br>
            This updates the request status to <strong>FULFILLED</strong>, adds a record to
            <code>donations</code>, and updates the donor&rsquo;s last donation date in one transaction.
        </p>
        <form action="${ctx}/admin/requests" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="fulfill">
            <input type="hidden" id="fulfillRequestId" name="requestId" value="">

            <div class="form-group">
                <label for="fulfillDonorId">Assigned Donor <span class="req">*</span></label>
                <select id="fulfillDonorId" name="donorId" class="form-control" required>
                    <option value="">-- Select Donor --</option>
                    <c:forEach var="d" items="${allDonors}">
                        <option value="${d.donorId}" data-blood-group="<c:out value='${d.bloodGroup}'/>"
                                data-can-donate="${d.available && d.userActive}">
                            <c:out value="${d.fullName}" /> (<c:out value="${d.bloodGroup}" /> - <c:out value="${d.city}" />)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-grid">
                <div class="form-group">
                    <label for="fulfillUnits">Units Donated (1&ndash;5) <span class="req">*</span></label>
                    <input id="fulfillUnits" type="number" name="unitsDonated" min="1" max="5" value="1" class="form-control" required>
                </div>
                <div class="form-group">
                    <label for="fulfillDate">Donation Date <span class="req">*</span></label>
                    <input id="fulfillDate" type="date" name="donationDate" value="${today}" class="form-control" required>
                </div>
            </div>

            <div class="form-group">
                <label for="fulfillRemarks">Donation Remarks</label>
                <input id="fulfillRemarks" type="text" name="remarks" class="form-control" maxlength="300" placeholder="e.g. Transfusion completed smoothly">
            </div>

            <div class="form-group">
                <label for="fulfillAdminNotes">Admin Notes for Requester</label>
                <input id="fulfillAdminNotes" type="text" name="adminNotes" class="form-control" maxlength="500" placeholder="Optional note visible on tracking page">
            </div>

            <div class="btn-group mt-2">
                <button type="submit" class="btn btn-success" style="flex:1;">Confirm &amp; Fulfill</button>
                <button type="button" class="btn btn-outline" onclick="closeModal('fulfillModal')">Cancel</button>
            </div>
        </form>
    </div>
</div>

<script>
document.querySelectorAll('.js-fulfill-btn').forEach(function (btn) {
    btn.addEventListener('click', function () {
        window.openFulfillModal(
            btn.getAttribute('data-request-id'),
            btn.getAttribute('data-blood-group'),
            btn.getAttribute('data-patient'),
            btn.getAttribute('data-units'),
            btn.getAttribute('data-donor-id')
        );
    });
});
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
