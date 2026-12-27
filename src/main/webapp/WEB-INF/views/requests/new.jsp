<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Submit Blood Request - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main class="container page-section">
    <div class="card form-card">
        <div class="card-header">
            <div>
                <h1 style="font-size:1.55rem;font-weight:800;color:#111827;">Submit Blood Donation Request</h1>
                <p class="text-muted text-small">Provide accurate patient and hospital information so donors and admins can respond quickly.</p>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <c:if test="${not empty targetDonor}">
            <div class="alert alert-info">
                <span>
                    Requesting directly from donor:
                    <strong><c:out value="${targetDonor.fullName}" /></strong>
                    (<c:out value="${targetDonor.bloodGroup}" />, <c:out value="${targetDonor.city}" />)
                </span>
            </div>
        </c:if>

        <c:set var="bgValue" value="${not empty param.bloodGroup ? param.bloodGroup : (not empty targetDonor ? targetDonor.bloodGroup : prefillBloodGroup)}" />
        <c:set var="cityValue" value="${not empty param.city ? param.city : (not empty targetDonor ? targetDonor.city : (not empty prefillCity ? prefillCity : sessionScope.currentUser.city))}" />
        <c:set var="phoneValue" value="${not empty param.contactPhone ? param.contactPhone : sessionScope.currentUser.phone}" />

        <form action="${ctx}/requests/new" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
            <c:if test="${not empty targetDonor}">
                <input type="hidden" name="donorId" value="${targetDonor.donorId}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label for="patientName">Patient Name <span class="req">*</span></label>
                    <input id="patientName" type="text" name="patientName" class="form-control"
                           value="<c:out value='${param.patientName}'/>" required maxlength="100" placeholder="Full name of patient">
                </div>

                <div class="form-group">
                    <label for="bloodGroup">Blood Group Required <span class="req">*</span></label>
                    <select id="bloodGroup" name="bloodGroup" class="form-control" required>
                        <option value="">-- Select Blood Group --</option>
                        <c:forEach var="bg" items="${bloodGroups}">
                            <option value="<c:out value='${bg}'/>" ${bgValue == bg ? 'selected' : ''}>
                                <c:out value="${bg}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="unitsRequired">Units Required (1&ndash;10) <span class="req">*</span></label>
                    <input id="unitsRequired" type="number" name="unitsRequired" min="1" max="10"
                           class="form-control" value="${empty param.unitsRequired ? 1 : param.unitsRequired}" required>
                </div>

                <div class="form-group">
                    <label for="urgency">Urgency Level <span class="req">*</span></label>
                    <select id="urgency" name="urgency" class="form-control" required>
                        <option value="NORMAL" ${param.urgency == 'NORMAL' ? 'selected' : ''}>Normal</option>
                        <option value="URGENT" ${param.urgency == 'URGENT' ? 'selected' : ''}>Urgent</option>
                        <option value="CRITICAL" ${param.urgency == 'CRITICAL' ? 'selected' : ''}>Critical (Emergency)</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="hospitalName">Hospital Name <span class="req">*</span></label>
                    <input id="hospitalName" type="text" name="hospitalName" class="form-control"
                           value="<c:out value='${param.hospitalName}'/>" required maxlength="150" placeholder="e.g. AIIMS / City Hospital">
                </div>

                <div class="form-group">
                    <label for="city">City <span class="req">*</span></label>
                    <input id="city" type="text" name="city" class="form-control"
                           value="<c:out value='${cityValue}'/>" required maxlength="80" placeholder="Hospital city">
                </div>

                <div class="form-group">
                    <label for="contactPhone">Contact Phone <span class="req">*</span></label>
                    <input id="contactPhone" type="tel" name="contactPhone" class="form-control"
                           value="<c:out value='${phoneValue}'/>" required placeholder="10-digit mobile number">
                </div>

                <div class="form-group">
                    <label for="requiredDate">Required By Date <span class="req">*</span></label>
                    <input id="requiredDate" type="date" name="requiredDate" class="form-control"
                           value="${empty param.requiredDate ? defaultDate : param.requiredDate}" required>
                </div>

                <div class="form-group full">
                    <label for="reason">Medical Reason / Additional Notes</label>
                    <textarea id="reason" name="reason" class="form-control" maxlength="500"
                              placeholder="e.g. Surgery, trauma, thalassemia, ward number..."><c:out value="${param.reason}" /></textarea>
                </div>
            </div>

            <div class="btn-group mt-2">
                <button type="submit" class="btn btn-primary btn-lg">Submit Blood Request</button>
                <a href="${ctx}/requests/track" class="btn btn-outline btn-lg">View My Requests</a>
            </div>
        </form>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
