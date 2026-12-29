/* ============================================================
   LifeLink - Client-Side Enhancements & Form Validation
   (Server-side validation is always enforced in Servlets.)
   ============================================================ */

(function () {
    'use strict';

    // 1. Mobile Navigation Toggle
    const navToggle = document.getElementById('navToggle');
    const navbar = document.getElementById('siteNavbar');
    if (navToggle && navbar) {
        navToggle.addEventListener('click', function () {
            const isOpen = navbar.classList.toggle('open');
            navToggle.setAttribute('aria-expanded', String(isOpen));
        });
    }

    // 2. Dismissible & Auto-hiding Flash Alerts
    document.querySelectorAll('.alert-close').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const alert = btn.closest('.alert');
            if (alert) {
                alert.remove();
            }
        });
    });

    document.querySelectorAll('.alert[data-autohide="true"]').forEach(function (alert) {
        setTimeout(function () {
            alert.style.transition = 'opacity 0.35s ease';
            alert.style.opacity = '0';
            setTimeout(function () { alert.remove(); }, 350);
        }, 5500);
    });

    // 3. Confirmation Dialog for Destructive Actions
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            const msg = el.getAttribute('data-confirm') || 'Are you sure?';
            if (!window.confirm(msg)) {
                e.preventDefault();
            }
        });
        if (el.tagName === 'FORM') {
            el.addEventListener('submit', function (e) {
                const msg = el.getAttribute('data-confirm') || 'Are you sure?';
                if (!window.confirm(msg)) {
                    e.preventDefault();
                }
            });
        }
    });

    // 4. Password Confirmation Check
    document.querySelectorAll('form[data-validate="register"]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            const pwd = form.querySelector('input[name="password"]');
            const confirm = form.querySelector('input[name="confirmPassword"]');
            const phone = form.querySelector('input[name="phone"]');
            const errors = [];

            if (pwd && pwd.value.length < 8) {
                errors.push('Password must be at least 8 characters long.');
            }
            if (pwd && confirm && pwd.value !== confirm.value) {
                errors.push('Password and Confirm Password do not match.');
            }
            if (phone) {
                const digits = phone.value.replace(/[\s\-()+]/g, '');
                if (!/^\d{10,15}$/.test(digits)) {
                    errors.push('Please enter a valid 10 to 15 digit phone number.');
                }
            }

            const ageInput = form.querySelector('input[name="age"]');
            if (ageInput) {
                const age = parseInt(ageInput.value, 10);
                if (isNaN(age) || age < 18 || age > 65) {
                    errors.push('Donor age must be between 18 and 65 years.');
                }
            }

            const weightInput = form.querySelector('input[name="weightKg"]');
            if (weightInput) {
                const w = parseFloat(weightInput.value);
                if (isNaN(w) || w < 45) {
                    errors.push('Donor weight must be at least 45 kg.');
                }
            }

            if (errors.length > 0) {
                e.preventDefault();
                window.alert(errors.join('\n'));
            }
        });
    });

    // 5. Blood Compatibility Widget on Home Page
    const compatData = {
        'O-':  { donateTo: 'All Groups (Universal Donor)', receiveFrom: 'O-' },
        'O+':  { donateTo: 'O+, A+, B+, AB+', receiveFrom: 'O+, O-' },
        'A-':  { donateTo: 'A+, A-, AB+, AB-', receiveFrom: 'A-, O-' },
        'A+':  { donateTo: 'A+, AB+', receiveFrom: 'A+, A-, O+, O-' },
        'B-':  { donateTo: 'B+, B-, AB+, AB-', receiveFrom: 'B-, O-' },
        'B+':  { donateTo: 'B+, AB+', receiveFrom: 'B+, B-, O+, O-' },
        'AB-': { donateTo: 'AB+, AB-', receiveFrom: 'AB-, A-, B-, O-' },
        'AB+': { donateTo: 'AB+ Only', receiveFrom: 'All Groups (Universal Recipient)' }
    };

    const compatButtons = document.querySelectorAll('.compat-btn');
    const donateOut = document.getElementById('compatDonateTo');
    const receiveOut = document.getElementById('compatReceiveFrom');
    const selectedOut = document.getElementById('compatSelected');

    compatButtons.forEach(function (btn) {
        btn.addEventListener('click', function () {
            const bg = btn.getAttribute('data-group');
            const info = compatData[bg];
            if (!info) return;
            compatButtons.forEach(function (b) { b.classList.remove('active'); });
            btn.classList.add('active');
            if (selectedOut) selectedOut.textContent = bg;
            if (donateOut) donateOut.textContent = info.donateTo;
            if (receiveOut) receiveOut.textContent = info.receiveFrom;
        });
    });

    // 6. Live Table Filter Helper
    document.querySelectorAll('[data-table-filter]').forEach(function (input) {
        const selector = input.getAttribute('data-table-filter');
        const table = document.querySelector(selector);
        if (!table) return;
        input.addEventListener('input', function () {
            const term = input.value.trim().toLowerCase();
            table.querySelectorAll('tbody tr').forEach(function (row) {
                row.style.display = row.textContent.toLowerCase().includes(term) ? '' : 'none';
            });
        });
    });

    // 7. Admin Modal Helpers (global for JSP inline triggers)
    window.openFulfillModal = function (requestId, bloodGroup, patientName, units, suggestedDonorId) {
        const modal = document.getElementById('fulfillModal');
        if (!modal) return;
        document.getElementById('fulfillRequestId').value = requestId;
        document.getElementById('fulfillPatientLabel').textContent = patientName + ' (' + bloodGroup + ')';
        document.getElementById('fulfillUnits').value = Math.min(units || 1, 5);
        const donorSelect = document.getElementById('fulfillDonorId');
        if (donorSelect) {
            // Offer only active, available donors with a compatible group (the server checks again)
            Array.from(donorSelect.options).slice(1).forEach(function (opt) {
                const compatible = ['A', 'B', '+'].every(function (antigen) {
                    return !opt.dataset.bloodGroup.includes(antigen) || bloodGroup.includes(antigen);
                });
                opt.disabled = opt.hidden = !compatible || opt.dataset.canDonate !== 'true';
            });
            donorSelect.value = suggestedDonorId || '';
            if (donorSelect.selectedIndex < 0 || donorSelect.options[donorSelect.selectedIndex].disabled) {
                donorSelect.selectedIndex = 0;
            }
        }
        modal.classList.add('open');
    };

    window.closeModal = function (id) {
        const modal = document.getElementById(id);
        if (modal) modal.classList.remove('open');
    };

    window.openModal = function (id) {
        const modal = document.getElementById(id);
        if (modal) modal.classList.add('open');
    };

    document.querySelectorAll('.modal-backdrop').forEach(function (backdrop) {
        backdrop.addEventListener('click', function (e) {
            if (e.target === backdrop) {
                backdrop.classList.remove('open');
            }
        });
    });
})();
