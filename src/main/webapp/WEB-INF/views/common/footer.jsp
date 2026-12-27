<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<footer class="footer">
    <div class="container">
        <div class="footer-grid">
            <div>
                <h4 style="font-size:1.15rem;">LifeLink</h4>
                <p style="font-size:0.88rem;line-height:1.65;color:#d1d5db;">
                    A modern blood donation management platform connecting verified donors,
                    patients, and administrators in real time. Built with Java 17, Servlets, JSP, JDBC, and MySQL.
                </p>
            </div>
            <div>
                <h4>Quick Links</h4>
                <ul>
                    <li><a href="${pageContext.request.contextPath}/home">Home</a></li>
                    <li><a href="${pageContext.request.contextPath}/donors/search">Search Donors</a></li>
                    <li><a href="${pageContext.request.contextPath}/requests/new">Submit Blood Request</a></li>
                    <li><a href="${pageContext.request.contextPath}/requests/track">Track Request Status</a></li>
                </ul>
            </div>
            <div>
                <h4>Portals</h4>
                <ul>
                    <li><a href="${pageContext.request.contextPath}/register/donor">Donor Registration</a></li>
                    <li><a href="${pageContext.request.contextPath}/register/requester">Requester Registration</a></li>
                    <li><a href="${pageContext.request.contextPath}/auth/login">Sign In (All Roles)</a></li>
                </ul>
            </div>
            <div>
                <h4>Emergency Info</h4>
                <ul>
                    <li>24/7 Helpline: 104 / 108</li>
                    <li>Email: help@lifelink.org</li>
                    <li>Donation Interval: 90 Days</li>
                    <li>Eligibility: 18&ndash;65 yrs, &ge; 45 kg</li>
                </ul>
            </div>
        </div>
        <div class="footer-bottom">
            <span>&copy; 2026 LifeLink Blood Donation Management System</span>
            <span>Advanced Java MVC Project &middot; Apache Tomcat 9 &amp; MySQL 8</span>
        </div>
    </div>
</footer>
<script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
</body>
</html>
