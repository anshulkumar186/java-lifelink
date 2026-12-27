<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="Find Blood Donors - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main class="container page-section">
    <div class="section-header">
        <div>
            <h1 class="section-title">Find Blood Donors</h1>
            <p class="section-subtitle">Search verified donors by blood group, city, and current availability.</p>
        </div>
        <c:if test="${not empty sessionScope.currentUser}">
            <a href="${ctx}/requests/new" class="btn btn-primary">+ Submit Blood Request</a>
        </c:if>
    </div>

    <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

    <!-- Search Filter Form -->
    <div class="card mb-3">
        <form action="${ctx}/donors/search" method="get" class="filter-bar">
            <div class="form-group">
                <label for="bloodGroup">Blood Group</label>
                <select id="bloodGroup" name="bloodGroup" class="form-control">
                    <option value="ALL" ${selectedBloodGroup == 'ALL' ? 'selected' : ''}>All Blood Groups</option>
                    <c:forEach var="bg" items="${bloodGroups}">
                        <option value="<c:out value='${bg}'/>" ${selectedBloodGroup == bg ? 'selected' : ''}>
                            <c:out value="${bg}" />
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="city">City</label>
                <input id="city" type="text" name="city" list="cityList" class="form-control"
                       value="<c:out value='${selectedCity}'/>" placeholder="Enter city (e.g. Delhi)">
                <datalist id="cityList">
                    <c:forEach var="c" items="${cities}">
                        <option value="<c:out value='${c}'/>"></option>
                    </c:forEach>
                </datalist>
            </div>

            <div class="form-group">
                <label for="availability">Availability</label>
                <select id="availability" name="availability" class="form-control">
                    <option value="ALL" ${selectedAvailability == 'ALL' ? 'selected' : ''}>All Statuses</option>
                    <option value="AVAILABLE" ${selectedAvailability == 'AVAILABLE' ? 'selected' : ''}>Available Only</option>
                    <option value="UNAVAILABLE" ${selectedAvailability == 'UNAVAILABLE' ? 'selected' : ''}>Unavailable</option>
                </select>
            </div>

            <div class="btn-group">
                <button type="submit" class="btn btn-primary" style="flex:1;">Search Donors</button>
                <a href="${ctx}/donors/search" class="btn btn-outline">Reset</a>
            </div>
        </form>
    </div>

    <!-- Results Count -->
    <div class="mb-2 text-small text-muted">
        Showing <strong><c:out value="${fn:length(donors)}" /></strong> donor(s)
        <c:if test="${selectedBloodGroup != 'ALL'}"> for blood group <strong><c:out value="${selectedBloodGroup}" /></strong></c:if>
        <c:if test="${not empty selectedCity}"> in <strong><c:out value="${selectedCity}" /></strong></c:if>
    </div>

    <!-- Donor Results Grid -->
    <c:choose>
        <c:when test="${empty donors}">
            <div class="card empty-state">
                <h3>No matching donors found</h3>
                <p>Try widening your city filter or selecting &ldquo;All Blood Groups&rdquo;, or submit a general blood request so our team can assist.</p>
                <div class="btn-group mt-2" style="justify-content:center;">
                    <a href="${ctx}/donors/search" class="btn btn-outline">Show All Donors</a>
                    <a href="${ctx}/requests/new" class="btn btn-primary">Submit Blood Request</a>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <div class="donor-grid">
                <c:forEach var="d" items="${donors}">
                    <div class="donor-card">
                        <div class="donor-card-top">
                            <div>
                                <div class="donor-name"><c:out value="${d.fullName}" /></div>
                                <div class="text-small text-muted"><c:out value="${d.city}" /></div>
                            </div>
                            <span class="blood-badge"><c:out value="${d.bloodGroup}" /></span>
                        </div>

                        <div style="display:flex;gap:0.45rem;flex-wrap:wrap;">
                            <span class="badge badge-${fn:toLowerCase(d.availabilityStatus)}">
                                <c:out value="${d.availabilityStatus}" />
                            </span>
                            <c:choose>
                                <c:when test="${d.eligibleToDonate}">
                                    <span class="badge badge-info">Eligible Now</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-warning">Eligible in <c:out value="${d.daysUntilEligible}" />d</span>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <div class="donor-meta">
                            <div>Age: <strong><c:out value="${d.age}" /> yrs</strong></div>
                            <div>Gender: <strong><c:out value="${d.gender}" /></strong></div>
                            <div>Donations: <strong><c:out value="${d.totalDonations}" /></strong></div>
                            <div>
                                Phone:
                                <strong>
                                    <c:choose>
                                        <c:when test="${not empty sessionScope.currentUser}">
                                            <c:out value="${d.phone}" />
                                        </c:when>
                                        <c:otherwise>
                                            Sign in to view
                                        </c:otherwise>
                                    </c:choose>
                                </strong>
                            </div>
                        </div>

                        <c:choose>
                            <c:when test="${not empty sessionScope.currentUser}">
                                <c:url var="reqUrl" value="/requests/new">
                                    <c:param name="donorId" value="${d.donorId}" />
                                    <c:param name="bloodGroup" value="${d.bloodGroup}" />
                                    <c:param name="city" value="${d.city}" />
                                </c:url>
                                <a href="${reqUrl}" class="btn btn-primary btn-sm btn-block">Request Blood</a>
                            </c:when>
                            <c:otherwise>
                                <a href="${ctx}/auth/login" class="btn btn-outline btn-sm btn-block">Sign In to Request</a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
