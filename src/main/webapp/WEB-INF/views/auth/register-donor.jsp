<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Donor Registration - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main class="container page-section">
    <div class="card form-card">
        <div class="card-header">
            <div>
                <h1 style="font-size:1.55rem;font-weight:800;color:#111827;">Become a Blood Donor</h1>
                <p class="text-muted text-small">Register your profile so patients and hospitals can reach you when needed.</p>
            </div>
            <span class="badge badge-available">Ages 18&ndash;65</span>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <form action="${ctx}/register/donor" method="post" data-validate="register">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <div class="form-grid">
                <div class="form-group">
                    <label for="fullName">Full Name <span class="req">*</span></label>
                    <input id="fullName" type="text" name="fullName" class="form-control"
                           value="<c:out value='${param.fullName}'/>" required maxlength="100" placeholder="e.g. Aarav Sharma">
                </div>

                <div class="form-group">
                    <label for="email">Email Address <span class="req">*</span></label>
                    <input id="email" type="email" name="email" class="form-control"
                           value="<c:out value='${param.email}'/>" required maxlength="120" placeholder="aarav@example.com">
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number <span class="req">*</span></label>
                    <input id="phone" type="tel" name="phone" class="form-control"
                           value="<c:out value='${param.phone}'/>" required placeholder="10-digit mobile number">
                </div>

                <div class="form-group">
                    <label for="city">City <span class="req">*</span></label>
                    <input id="city" type="text" name="city" class="form-control"
                           value="<c:out value='${param.city}'/>" required maxlength="80" placeholder="e.g. Delhi">
                </div>

                <div class="form-group">
                    <label for="bloodGroup">Blood Group <span class="req">*</span></label>
                    <select id="bloodGroup" name="bloodGroup" class="form-control" required>
                        <option value="">-- Select Blood Group --</option>
                        <c:forEach var="bg" items="${bloodGroups}">
                            <option value="<c:out value='${bg}'/>" ${param.bloodGroup == bg ? 'selected' : ''}>
                                <c:out value="${bg}" />
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label for="gender">Gender <span class="req">*</span></label>
                    <select id="gender" name="gender" class="form-control" required>
                        <option value="">-- Select Gender --</option>
                        <option value="MALE" ${param.gender == 'MALE' ? 'selected' : ''}>Male</option>
                        <option value="FEMALE" ${param.gender == 'FEMALE' ? 'selected' : ''}>Female</option>
                        <option value="OTHER" ${param.gender == 'OTHER' ? 'selected' : ''}>Other</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="age">Age (years) <span class="req">*</span></label>
                    <input id="age" type="number" name="age" min="18" max="65" class="form-control"
                           value="<c:out value='${param.age}'/>" required placeholder="18 to 65">
                </div>

                <div class="form-group">
                    <label for="weightKg">Weight (kg) <span class="req">*</span></label>
                    <input id="weightKg" type="number" name="weightKg" min="45" max="250" step="0.5"
                           class="form-control" value="<c:out value='${param.weightKg}'/>" required placeholder="Minimum 45 kg">
                </div>

                <div class="form-group">
                    <label for="lastDonationDate">Last Donation Date (optional)</label>
                    <input id="lastDonationDate" type="date" name="lastDonationDate" class="form-control"
                           value="<c:out value='${param.lastDonationDate}'/>">
                    <span class="field-hint">Leave blank if donating for the first time.</span>
                </div>

                <div class="form-group">
                    <label for="availabilityStatus">Current Availability</label>
                    <select id="availabilityStatus" name="availabilityStatus" class="form-control">
                        <option value="AVAILABLE" ${param.availabilityStatus != 'UNAVAILABLE' ? 'selected' : ''}>Available to Donate</option>
                        <option value="UNAVAILABLE" ${param.availabilityStatus == 'UNAVAILABLE' ? 'selected' : ''}>Temporarily Unavailable</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="password">Password <span class="req">*</span></label>
                    <input id="password" type="password" name="password" class="form-control"
                           required minlength="8" placeholder="Minimum 8 characters">
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password <span class="req">*</span></label>
                    <input id="confirmPassword" type="password" name="confirmPassword" class="form-control"
                           required minlength="8" placeholder="Re-enter password">
                </div>

                <div class="form-group full">
                    <label for="address">Street Address (optional)</label>
                    <input id="address" type="text" name="address" class="form-control"
                           value="<c:out value='${param.address}'/>" maxlength="255" placeholder="Area, landmark, pincode">
                </div>

                <div class="form-group full">
                    <label for="medicalNotes">Medical Notes (optional)</label>
                    <textarea id="medicalNotes" name="medicalNotes" class="form-control" maxlength="500"
                              placeholder="Allergies, medications, or recent illnesses if any"><c:out value="${param.medicalNotes}" /></textarea>
                </div>
            </div>

            <button type="submit" class="btn btn-primary btn-lg btn-block mt-2">Create Donor Account</button>
        </form>

        <p class="text-center text-small text-muted mt-3">
            Already registered? <a href="${ctx}/auth/login"><strong>Sign in here</strong></a>
            &nbsp;|&nbsp;
            Need blood instead? <a href="${ctx}/register/requester"><strong>Register as Requester</strong></a>
        </p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
