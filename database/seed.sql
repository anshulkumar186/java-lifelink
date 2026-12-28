-- ============================================================
-- LifeLink - Blood Donation Management System
-- Sample Demonstration Seed Data (MySQL 8.0)
--
-- Demo Login Credentials (hashed with PBKDF2WithHmacSHA256):
--   Admin     : admin@lifelink.org          / Admin@123
--   Donor     : aarav.sharma@example.com    / Donor@123
--               (all sample donors use     Donor@123)
--   Requester : rohit.kapoor@example.com    / Requester@123
--               (all sample requesters use Requester@123)
-- ============================================================

USE lifelink;

-- Clear existing rows safely (optional for re-seeding)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE donations;
TRUNCATE TABLE blood_requests;
TRUNCATE TABLE donors;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. USERS (1 Admin + 10 Donors + 4 Requesters = 15 users)
-- ------------------------------------------------------------
INSERT INTO users (user_id, full_name, email, password_hash, phone, city, role, is_active) VALUES
(1,  'Dr. Meeran Nair',   'admin@lifelink.org',           'pbkdf2$120000$77j6g6zRmDnZI2AYUXrnAw==$JXY/Cue6VnWuF1nfNipvX2brAc0fOPV7wpn3mc8Y4Zs=', '9810000001', 'Delhi',     'ADMIN',     1),

(2,  'Aarav Sharma',     'aarav.sharma@example.com',     'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9811110001', 'Delhi',     'DONOR',     1),
(3,  'Priya Verma',      'priya.verma@example.com',      'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9822220002', 'Mumbai',    'DONOR',     1),
(4,  'Rohan Kulkarni',   'rohan.kulkarni@example.com',   'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9833330003', 'Pune',      'DONOR',     1),
(5,  'Ananya Iyer',      'ananya.iyer@example.com',      'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9844440004', 'Bengaluru', 'DONOR',     1),
(6,  'Vikram Singh',     'vikram.singh@example.com',     'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9855550005', 'Jaipur',    'DONOR',     1),
(7,  'Neha Gupta',       'neha.gupta@example.com',       'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9866660006', 'Delhi',     'DONOR',     1),
(8,  'Arjun Menon',      'arjun.menon@example.com',      'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9877770007', 'Chennai',   'DONOR',     1),
(9,  'Kavya Reddy',      'kavya.reddy@example.com',      'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9888880008', 'Hyderabad', 'DONOR',     1),
(10, 'Siddharth Joshi',  'siddharth.joshi@example.com',  'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9899990009', 'Mumbai',    'DONOR',     1),
(11, 'Ishita Banerjee',  'ishita.banerjee@example.com',  'pbkdf2$120000$k+s6vY6l5SkeXyyaJ92FwA==$pzKw+gPRVwBS3NwAz0WbkJwI/CuImPkBFM98QoQN+oo=', '9812120010', 'Kolkata',   'DONOR',     1),

(12, 'Rohit Kapoor',     'rohit.kapoor@example.com',     'pbkdf2$120000$IsOh6GCO9WqlIfj675UvrQ==$4RrP4Snr5AC6C4scE9U2iuLgqrE1DEkL91xUckLjWQw=', '9711110011', 'Delhi',     'REQUESTER', 1),
(13, 'Sneha Deshmukh',   'sneha.deshmukh@example.com',   'pbkdf2$120000$IsOh6GCO9WqlIfj675UvrQ==$4RrP4Snr5AC6C4scE9U2iuLgqrE1DEkL91xUckLjWQw=', '9722220012', 'Mumbai',    'REQUESTER', 1),
(14, 'Karan Malhotra',   'karan.malhotra@example.com',   'pbkdf2$120000$IsOh6GCO9WqlIfj675UvrQ==$4RrP4Snr5AC6C4scE9U2iuLgqrE1DEkL91xUckLjWQw=', '9733330013', 'Bengaluru', 'REQUESTER', 1),
(15, 'Pooja Chatterjee', 'pooja.chatterjee@example.com', 'pbkdf2$120000$IsOh6GCO9WqlIfj675UvrQ==$4RrP4Snr5AC6C4scE9U2iuLgqrE1DEkL91xUckLjWQw=', '9744440014', 'Kolkata',   'REQUESTER', 1);

-- ------------------------------------------------------------
-- 2. DONORS (Covering all 8 blood groups)
-- ------------------------------------------------------------
INSERT INTO donors (donor_id, user_id, blood_group, age, gender, weight_kg, last_donation_date, availability_status, medical_notes, address) VALUES
(1,  2,  'O+',  26, 'MALE',   72.50, '2026-07-15', 'AVAILABLE',   'No allergies, regular donor',          'Lajpat Nagar, New Delhi'),
(2,  3,  'A+',  24, 'FEMALE', 58.00, '2026-06-20', 'AVAILABLE',   'Healthy, cleared for donation',        'Bandra West, Mumbai'),
(3,  4,  'B+',  31, 'MALE',   78.00, '2026-11-10', 'UNAVAILABLE', 'Recent donation recovery period',      'Kothrud, Pune'),
(4,  5,  'O-',  29, 'FEMALE', 55.50, '2026-05-12', 'AVAILABLE',   'Universal donor, ready on call',       'Indiranagar, Bengaluru'),
(5,  6,  'AB+', 35, 'MALE',   81.00, NULL,         'AVAILABLE',   'First-time registered donor',          'Malviya Nagar, Jaipur'),
(6,  7,  'B-',  23, 'FEMALE', 52.00, '2026-08-01', 'AVAILABLE',   'No medications',                       'Rohini Sector 7, Delhi'),
(7,  8,  'A-',  33, 'MALE',   75.00, '2026-04-18', 'AVAILABLE',   'Available weekends and emergencies',   'Adyar, Chennai'),
(8,  9,  'AB-', 27, 'FEMALE', 60.00, '2026-09-05', 'AVAILABLE',   'Healthy voluntary donor',              'Banjara Hills, Hyderabad'),
(9,  10, 'O+',  28, 'MALE',   70.00, '2026-10-25', 'UNAVAILABLE', 'Wait period until late January',       'Andheri East, Mumbai'),
(10, 11, 'A+',  30, 'FEMALE', 57.00, '2026-07-02', 'AVAILABLE',   'Regular campus blood camp donor',      'Salt Lake Sector V, Kolkata');

-- ------------------------------------------------------------
-- 3. BLOOD_REQUESTS (Mixed statuses & urgency levels)
-- ------------------------------------------------------------
INSERT INTO blood_requests (request_id, requester_id, donor_id, patient_name, blood_group, units_required, hospital_name, city, contact_phone, urgency, required_date, reason, status, admin_notes) VALUES
(1, 12, 1,    'Suresh Kapoor',    'O+',  2, 'AIIMS New Delhi',           'Delhi',     '9711110011', 'CRITICAL', '2026-12-28', 'Emergency cardiac surgery',       'PENDING',   NULL),
(2, 13, 2,    'Maya Deshmukh',    'A+',  1, 'Lilavati Hospital',         'Mumbai',    '9722220012', 'URGENT',   '2026-12-29', 'Scheduled orthopedic procedure',  'APPROVED',  'Donor notified and confirmed availability.'),
(3, 14, 4,    'Raghav Malhotra',  'O-',  2, 'Manipal Hospital',          'Bengaluru', '9733330013', 'CRITICAL', '2026-12-27', 'Trauma ICU transfusion',          'APPROVED',  'Priority escalation active.'),
(4, 15, 10,   'Subhas Chatterjee','A+',  1, 'Apollo Gleneagles',         'Kolkata',   '9744440014', 'NORMAL',   '2026-12-30', 'Anemia treatment',                'PENDING',   NULL),
(5, 12, 6,    'Nidhi Verma',      'B-',  1, 'Max Super Speciality',      'Delhi',     '9711110011', 'URGENT',   '2026-12-31', 'Post-operative support',          'PENDING',   NULL),
(6, 12, 1,    'Harshvardhan Jain','O+',  1, 'Safdarjung Hospital',       'Delhi',     '9711110011', 'NORMAL',   '2026-07-15', 'Elective surgery support',        'FULFILLED', 'Fulfilled and logged in donation history.'),
(7, 13, 2,    'Komal Patil',      'A+',  1, 'KEM Hospital',              'Mumbai',    '9722220012', 'URGENT',   '2026-06-20', 'Maternity ward requirement',      'FULFILLED', 'Completed smoothly with voluntary donor.'),
(8, 14, NULL, 'Devika Rao',       'AB-', 2, 'Fortis Hospital',           'Bengaluru', '9733330013', 'NORMAL',   '2026-12-10', 'Patient discharged early',        'CANCELLED', 'Cancelled by requester.');

-- ------------------------------------------------------------
-- 4. DONATIONS (Completed donation history)
-- ------------------------------------------------------------
INSERT INTO donations (donation_id, donor_id, request_id, blood_group, units_donated, donation_date, hospital_name, city, remarks, recorded_by) VALUES
(1, 1,  6,    'O+',  1, '2026-07-15', 'Safdarjung Hospital',       'Delhi',     'Completed for Request #6',      1),
(2, 2,  7,    'A+',  1, '2026-06-20', 'KEM Hospital',              'Mumbai',    'Completed for Request #7',      1),
(3, 3,  NULL, 'B+',  1, '2026-11-10', 'Sahyadri Blood Bank',       'Pune',      'Annual IT Park Donation Camp',  1),
(4, 4,  NULL, 'O-',  1, '2026-05-12', 'Red Cross Society',         'Bengaluru', 'Voluntary universal donation',  1),
(5, 6,  NULL, 'B-',  1, '2026-08-01', 'AIIMS Blood Centre',        'Delhi',     'Voluntary donation',            1),
(6, 7,  NULL, 'A-',  1, '2026-04-18', 'Apollo Hospital Blood Bank','Chennai',   'Community health drive',        1),
(7, 8,  NULL, 'AB-', 1, '2026-09-05', 'NIMS Blood Bank',           'Hyderabad', 'Voluntary rare-group donation', 1),
(8, 10, NULL, 'A+',  1, '2026-07-02', 'SSKM Blood Bank',           'Kolkata',   'College campus blood drive',    1);
