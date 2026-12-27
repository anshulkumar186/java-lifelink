<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Manage Donors - Admin - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Manage Donors</h1>
            <p>View, filter, activate/deactivate, update availability, or remove registered donors.</p>
        </div>
        <span class="user-pill" style="background:rgba(255,255,255,0.2);border-color:rgba(255,255,255,0.4);color:#fff;">
            <c:out value="${fn:length(donors)}" /> donor(s)
        </span>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <div class="subnav">
        <a href="${ctx}/admin/dashboard">Overview</a>
        <a href="${ctx}/admin/donors" class="active">Manage Donors</a>
        <a href="${ctx}/admin/requests">Manage Requests</a>
        <a href="${ctx}/admin/donations">Donation History</a>
    </div>

    <div class="card mb-3">
        <form action="${ctx}/admin/donors" method="get" class="filter-bar">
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
                <label for="availability">Availability</label>
                <select id="availability" name="availability" class="form-control">
                    <option value="ALL" ${selectedAvailability == 'ALL' ? 'selected' : ''}>All</option>
                    <option value="AVAILABLE" ${selectedAvailability == 'AVAILABLE' ? 'selected' : ''}>Available</option>
                    <option value="UNAVAILABLE" ${selectedAvailability == 'UNAVAILABLE' ? 'selected' : ''}>Unavailable</option>
                </select>
            </div>
            <div class="form-group">
                <label for="q">Name or City</label>
                <input id="q" type="text" name="q" class="form-control" value="<c:out value='${searchQuery}'/>" placeholder="Search donor...">
            </div>
            <div class="btn-group">
                <button type="submit" class="btn btn-primary" style="flex:1;">Filter</button>
                <a href="${ctx}/admin/donors" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>

    <div class="card">
        <div class="table-wrap">
            <table class="data-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Donor</th>
                        <th>Group</th>
                        <th>City &amp; Phone</th>
                        <th>Age / Wt</th>
                        <th>Donations</th>
                        <th>Availability</th>
                        <th>Account</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="d" items="${donors}">
                        <tr>
                            <td>#<c:out value="${d.donorId}" /></td>
                            <td>
                                <strong><c:out value="${d.fullName}" /></strong><br>
                                <span class="text-small text-muted"><c:out value="${d.email}" /></span>
                            </td>
                            <td><span class="blood-badge"><c:out value="${d.bloodGroup}" /></span></td>
                            <td>
                                <c:out value="${d.city}" /><br>
                                <span class="text-small text-muted"><c:out value="${d.phone}" /></span>
                            </td>
                            <td><c:out value="${d.age}" />y / <c:out value="${d.weightKg}" />kg</td>
                            <td><c:out value="${d.totalDonations}" /> (<c:out value="${d.totalUnitsDonated}" /> u)</td>
                            <td><span class="badge badge-${fn:toLowerCase(d.availabilityStatus)}"><c:out value="${d.availabilityStatus}" /></span></td>
                            <td>
                                <span class="badge ${d.userActive ? 'badge-active' : 'badge-inactive'}">
                                    ${d.userActive ? 'ACTIVE' : 'DISABLED'}
                                </span>
                            </td>
                            <td>
                                <div class="inline-actions">
                                    <form action="${ctx}/admin/donors" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="toggleAvailability">
                                        <input type="hidden" name="donorId" value="${d.donorId}">
                                        <button type="submit" class="btn btn-outline btn-sm">
                                            ${d.available ? 'Set Busy' : 'Set Free'}
                                        </button>
                                    </form>
                                    <form action="${ctx}/admin/donors" method="post">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="toggleActive">
                                        <input type="hidden" name="donorId" value="${d.donorId}">
                                        <button type="submit" class="btn btn-outline btn-sm">
                                            ${d.userActive ? 'Disable' : 'Enable'}
                                        </button>
                                    </form>
                                    <form action="${ctx}/admin/donors" method="post"
                                          data-confirm="Permanently delete donor ${d.fullName}?">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="donorId" value="${d.donorId}">
                                        <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty donors}">
                        <tr><td colspan="9" class="text-center text-muted" style="padding:2rem;">No donors match your filter.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
