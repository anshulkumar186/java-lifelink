package com.lifelink.model;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a registered blood donor joined with user contact information.
 */
public class Donor {
    public static final int ELIGIBILITY_DAYS = 90;

    private int donorId;
    private int userId;
    private String bloodGroup;
    private int age;
    private String gender;
    private double weightKg;
    private Date lastDonationDate;
    private String availabilityStatus;
    private String medicalNotes;
    private String address;
    private Timestamp createdAt;

    // Joined fields from users table
    private String fullName;
    private String email;
    private String phone;
    private String city;
    private boolean userActive;

    // Aggregated count for dashboards
    private int totalDonations;
    private int totalUnitsDonated;

    public Donor() {
    }

    public int getDonorId() {
        return donorId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
    }

    public Date getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(Date lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = medicalNotes;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public boolean isUserActive() {
        return userActive;
    }

    public void setUserActive(boolean userActive) {
        this.userActive = userActive;
    }

    public int getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(int totalDonations) {
        this.totalDonations = totalDonations;
    }

    public int getTotalUnitsDonated() {
        return totalUnitsDonated;
    }

    public void setTotalUnitsDonated(int totalUnitsDonated) {
        this.totalUnitsDonated = totalUnitsDonated;
    }

    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(availabilityStatus);
    }

    /**
     * Checks 90-day cooldown rule since the donor's last donation.
     */
    public boolean isEligibleToDonate() {
        if (lastDonationDate == null) {
            return true;
        }
        long daysSince = ChronoUnit.DAYS.between(lastDonationDate.toLocalDate(), LocalDate.now());
        return daysSince >= ELIGIBILITY_DAYS;
    }

    /**
     * Returns days remaining until eligible to donate again (0 if eligible now).
     */
    public long getDaysUntilEligible() {
        if (lastDonationDate == null) {
            return 0;
        }
        long daysSince = ChronoUnit.DAYS.between(lastDonationDate.toLocalDate(), LocalDate.now());
        return Math.max(0, ELIGIBILITY_DAYS - daysSince);
    }

    public String getNextEligibleDate() {
        if (lastDonationDate == null) {
            return "Eligible Now";
        }
        LocalDate next = lastDonationDate.toLocalDate().plusDays(ELIGIBILITY_DAYS);
        if (!next.isAfter(LocalDate.now())) {
            return "Eligible Now";
        }
        return next.toString();
    }
}
