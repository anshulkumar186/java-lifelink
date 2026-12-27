<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Edit Donor Profile - LifeLink" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<section class="dashboard-hero">
    <div class="container dashboard-hero-inner">
        <div>
            <h1>My Donor Profile</h1>
            <p>Keep your contact details, weight, and availability accurate for faster emergency matching.</p>
        </div>
        <span class="blood-badge" style="font-size:1.1rem;padding:0.4rem 1rem;"><c:out value="${donor.bloodGroup}" /></span>
    </div>
</section>

<main class="container" style="padding-bottom:3rem;">
    <div class="subnav">
        <a href="${ctx}/donor/dashboard">Dashboard</a>
        <a href="${ctx}/donor/profile" class="active">My Profile</a>
        <a href="${ctx}/donor/history">Donation History</a>
    </div>

    <div class="card form-card">
        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <form action="${ctx}/donor/profile" method="post">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">

            <div class="form-grid">
                <div class="form-group">
                    <label for="fullName">Full Name <span class="req">*</span></label>
                    <input id="fullName" type="text" name="fullName" class="form-control"
                           value="<c:out value='${donor.fullName}'/>" required maxlength="100">
                </div>

                <div class="form-group">
                    <label>Email Address (Read-only)</label>
                    <input type="email" class="form-control" value="<c:out value='${donor.email}'/>" disabled>
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number <span class="req">*</span></label>
                    <input id="phone" type="tel" name="phone" class="form-control"
                           value="<c:out value='${donor.phone}'/>" required>
                </div>

                <div class="form-group">
                    <label for="city">City <span class="req">*</span></label>
                    <input id="city" type="text" name="city" class="form-control"
                           value="<c:out value='${donor.city}'/>" required maxlength="80">
                </div>

                <div class="form-group">
                    <label>Blood Group (Contact Admin to Change)</label>
                    <input type="text" class="form-control" value="<c:out value='${donor.bloodGroup}'/>" disabled>
                </div>

                <div class="form-group">
                    <label for="availabilityStatus">Availability Status <span class="req">*</span></label>
                    <select id="availabilityStatus" name="availabilityStatus" class="form-control">
                        <option value="AVAILABLE" ${donor.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                        <option value="UNAVAILABLE" ${donor.availabilityStatus == 'UNAVAILABLE' ? 'selected' : ''}>UNAVAILABLE</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="age">Age (years) <span class="req">*</span></label>
                    <input id="age" type="number" name="age" min="18" max="65" class="form-control"
                           value="<c:out value='${donor.age}'/>" required>
                </div>

                <div class="form-group">
                    <label for="weightKg">Weight (kg) <span class="req">*</span></label>
                    <input id="weightKg" type="number" name="weightKg" min="45" max="250" step="0.5"
                           class="form-control" value="<c:out value='${donor.weightKg}'/>" required>
                </div>

                <div class="form-group full">
                    <label for="lastDonationDate">Last Donation Date</label>
                    <input id="lastDonationDate" type="date" name="lastDonationDate" class="form-control"
                           value="<c:out value='${donor.lastDonationDate}'/>">
                    <span class="field-hint">Used to calculate the 90-day eligibility countdown.</span>
                </div>

                <div class="form-group full">
                    <label for="address">Address</label>
                    <input id="address" type="text" name="address" class="form-control"
                           value="<c:out value='${donor.address}'/>" maxlength="255">
                </div>

                <div class="form-group full">
                    <label for="medicalNotes">Medical Notes</label>
                    <textarea id="medicalNotes" name="medicalNotes" class="form-control" maxlength="500"><c:out value="${donor.medicalNotes}" /></textarea>
                </div>
            </div>

            <div class="btn-group mt-2">
                <button type="submit" class="btn btn-primary">Save Changes</button>
                <a href="${ctx}/donor/dashboard" class="btn btn-outline">Cancel</a>
            </div>
        </form>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
