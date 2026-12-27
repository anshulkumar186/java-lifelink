<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="LifeLink - Blood Donation Management System" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/navbar.jsp" />

<main>
    <!-- Hero Section -->
    <section class="hero">
        <div class="container hero-grid">
            <div>
                <span class="hero-badge">&#10084; Every Drop Saves Up to Three Lives</span>
                <h1>Connect Blood Donors &amp; Patients in Minutes</h1>
                <p>
                    LifeLink is a secure, database-driven blood donation management platform built
                    to help hospitals, families, and voluntary donors coordinate life-saving transfusions quickly.
                </p>
                <div class="btn-group">
                    <a href="${ctx}/register/donor" class="btn btn-white btn-lg">Register as Donor</a>
                    <a href="${ctx}/donors/search" class="btn btn-outline-white btn-lg">Find Blood Donors</a>
                </div>
            </div>

            <!-- Quick Search Widget -->
            <div class="hero-panel">
                <h3>Quick Donor Search</h3>
                <form action="${ctx}/donors/search" method="get">
                    <div class="form-group">
                        <label for="quickBloodGroup">Blood Group</label>
                        <select id="quickBloodGroup" name="bloodGroup" class="form-control">
                            <option value="ALL">All Blood Groups</option>
                            <c:forEach var="bg" items="${bloodGroups}">
                                <option value="<c:out value='${bg}'/>"><c:out value="${bg}" /></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="quickCity">City</label>
                        <input id="quickCity" type="text" name="city" list="citySuggestions"
                               class="form-control" placeholder="e.g. Delhi, Mumbai, Bengaluru">
                        <datalist id="citySuggestions">
                            <c:forEach var="c" items="${cities}">
                                <option value="<c:out value='${c}'/>"></option>
                            </c:forEach>
                        </datalist>
                    </div>
                    <input type="hidden" name="availability" value="AVAILABLE">
                    <button type="submit" class="btn btn-primary btn-block mt-1">Search Available Donors</button>
                </form>
                <div class="text-center text-small text-muted mt-2">
                    Need blood urgently? <a href="${ctx}/register/requester"><strong>Register as Requester</strong></a>
                </div>
            </div>
        </div>
    </section>

    <!-- Live Statistics Strip -->
    <section class="stats-strip">
        <div class="container">
            <jsp:include page="/WEB-INF/views/common/alerts.jsp" />
            <div class="stats-grid">
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Registered Donors</div>
                        <div class="stat-value"><c:out value="${stats.totalDonors}" /></div>
                    </div>
                    <div class="stat-icon">&#128101;</div>
                </div>
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Available Now</div>
                        <div class="stat-value"><c:out value="${stats.availableDonors}" /></div>
                    </div>
                    <div class="stat-icon green">&#10004;</div>
                </div>
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Units Donated</div>
                        <div class="stat-value"><c:out value="${stats.totalUnitsDonated}" /></div>
                    </div>
                    <div class="stat-icon">&#129656;</div>
                </div>
                <div class="stat-card">
                    <div>
                        <div class="stat-label">Requests Fulfilled</div>
                        <div class="stat-value"><c:out value="${stats.fulfilledRequests}" /></div>
                    </div>
                    <div class="stat-icon blue">&#127973;</div>
                </div>
            </div>
        </div>
    </section>

    <!-- Live Blood Group Availability -->
    <section class="page-section">
        <div class="container">
            <div class="section-header">
                <div>
                    <h2 class="section-title">Available Donors by Blood Group</h2>
                    <p class="section-subtitle">Real-time counts queried directly from our MySQL database.</p>
                </div>
                <a href="${ctx}/donors/search" class="btn btn-outline btn-sm">View All Donors &rarr;</a>
            </div>
            <div class="bg-grid">
                <c:forEach var="entry" items="${stats.bloodGroupCounts}">
                    <c:url var="bgSearchUrl" value="/donors/search">
                        <c:param name="bloodGroup" value="${entry.key}" />
                        <c:param name="availability" value="AVAILABLE" />
                    </c:url>
                    <a href="${bgSearchUrl}" class="bg-tile">
                        <span class="group"><c:out value="${entry.key}" /></span>
                        <span class="count"><c:out value="${entry.value}" /> available</span>
                    </a>
                </c:forEach>
            </div>
        </div>
    </section>

    <!-- How It Works -->
    <section class="page-section" style="background:#fff;border-top:1px solid var(--border);border-bottom:1px solid var(--border);">
        <div class="container">
            <div class="text-center mb-4">
                <h2 class="section-title">How LifeLink Works</h2>
                <p class="section-subtitle">Simple, transparent, and role-based workflow from registration to donation.</p>
            </div>
            <div class="grid-3">
                <div class="step-card">
                    <div class="step-num">1</div>
                    <h3>Register Your Role</h3>
                    <p class="text-muted mt-1">
                        Join as a voluntary <strong>Donor</strong> with your blood group and eligibility info,
                        or as a <strong>Requester</strong> to raise and track patient blood requests.
                    </p>
                </div>
                <div class="step-card">
                    <div class="step-num">2</div>
                    <h3>Search or Request Blood</h3>
                    <p class="text-muted mt-1">
                        Filter verified donors by blood group and city in real time, or submit a structured
                        request with urgency level and hospital details.
                    </p>
                </div>
                <div class="step-card">
                    <div class="step-num">3</div>
                    <h3>Approve, Fulfill &amp; Track</h3>
                    <p class="text-muted mt-1">
                        Administrators review requests, coordinate matched donors, log completed donations,
                        and automatically update donor eligibility timelines.
                    </p>
                </div>
            </div>
        </div>
    </section>

    <!-- Interactive Blood Compatibility Guide -->
    <section class="page-section">
        <div class="container">
            <div class="card">
                <div class="card-header">
                    <div>
                        <h2 class="card-title">Blood Compatibility Quick Guide</h2>
                        <p class="text-muted text-small">Select a blood group to see who can donate and receive safely.</p>
                    </div>
                </div>
                <div class="compat-pills">
                    <c:forEach var="bg" items="${bloodGroups}" varStatus="st">
                        <button type="button" class="compat-btn ${bg == 'O-' ? 'active' : ''}"
                                data-group="<c:out value='${bg}'/>"><c:out value="${bg}" /></button>
                    </c:forEach>
                </div>
                <div class="grid-2">
                    <div style="background:var(--primary-soft);border:1px solid var(--primary-border);border-radius:10px;padding:1.1rem;">
                        <div class="text-small text-muted">Selected Group: <strong id="compatSelected">O-</strong> can donate to</div>
                        <div style="font-size:1.2rem;font-weight:800;color:var(--primary-dark);margin-top:0.25rem;" id="compatDonateTo">
                            All Groups (Universal Donor)
                        </div>
                    </div>
                    <div style="background:var(--info-bg);border:1px solid var(--info-border);border-radius:10px;padding:1.1rem;">
                        <div class="text-small text-muted">And can safely receive blood from</div>
                        <div style="font-size:1.2rem;font-weight:800;color:var(--info);margin-top:0.25rem;" id="compatReceiveFrom">
                            O-
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Call to Action Band -->
    <section class="page-section" style="padding-top:0;">
        <div class="container">
            <div class="cta-band">
                <div>
                    <h2>Ready to Make a Life-Saving Difference?</h2>
                    <p>Join our network of voluntary blood donors or manage active patient requests seamlessly.</p>
                </div>
                <div class="btn-group">
                    <a href="${ctx}/register/donor" class="btn btn-primary btn-lg">Become a Donor</a>
                    <a href="${ctx}/register/requester" class="btn btn-outline-white btn-lg">Need Blood?</a>
                </div>
            </div>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
