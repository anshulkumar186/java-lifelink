<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="My Donation History - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>Donation History</h1>
            <p>Total Donations: <strong><c:out value="${donor.totalDonations}" /></strong> &middot; Units Contributed: <strong><c:out value="${donor.totalUnitsDonated}" /></strong></p>
        </div>
        <button type="button" onclick="window.print()" class="btn btn-white btn-sm no-print">Print Record</button>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <div class="subnav no-print">
        <a href="${ctx}/donor/dashboard">Dashboard</a>
        <a href="${ctx}/donor/profile">My Profile</a>
        <a href="${ctx}/donor/history" class="active">Donation History</a>
    </div>

    <div class="card">
        <c:choose>
            <c:when test="${empty donations}">
                <div class="empty-state">
                    <h3>No donations recorded yet</h3>
                    <p>When you complete a blood donation, our administrators will log it here with full details.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Date</th>
                                <th>Blood Group</th>
                                <th>Units</th>
                                <th>Hospital</th>
                                <th>City</th>
                                <th>Linked Request</th>
                                <th>Remarks</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="dn" items="${donations}">
                                <tr>
                                    <td><strong>#<c:out value="${dn.donationId}" /></strong></td>
                                    <td><c:out value="${dn.donationDate}" /></td>
                                    <td><span class="blood-badge"><c:out value="${dn.bloodGroup}" /></span></td>
                                    <td><strong><c:out value="${dn.unitsDonated}" /> unit(s)</strong></td>
                                    <td><c:out value="${dn.hospitalName}" /></td>
                                    <td><c:out value="${dn.city}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty dn.requestId}">
                                                Req #<c:out value="${dn.requestId}" />
                                                <c:if test="${not empty dn.patientName}">
                                                    (<c:out value="${dn.patientName}" />)
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>Voluntary</c:otherwise>
                                        </c:choose>
                                    </td>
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
