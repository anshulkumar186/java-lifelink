package com.lifelink.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated metrics displayed on Home and Admin Dashboard views.
 */
public class DashboardStats {
    private int totalDonors;
    private int availableDonors;
    private int totalRequesters;
    private int totalRequests;
    private int pendingRequests;
    private int approvedRequests;
    private int fulfilledRequests;
    private int totalDonations;
    private int totalUnitsDonated;
    private Map<String, Integer> bloodGroupCounts = new LinkedHashMap<>();

    public int getTotalDonors() {
        return totalDonors;
    }

    public void setTotalDonors(int totalDonors) {
        this.totalDonors = totalDonors;
    }

    public int getAvailableDonors() {
        return availableDonors;
    }

    public void setAvailableDonors(int availableDonors) {
        this.availableDonors = availableDonors;
    }

    public int getTotalRequesters() {
        return totalRequesters;
    }

    public void setTotalRequesters(int totalRequesters) {
        this.totalRequesters = totalRequesters;
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(int totalRequests) {
        this.totalRequests = totalRequests;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public int getApprovedRequests() {
        return approvedRequests;
    }

    public void setApprovedRequests(int approvedRequests) {
        this.approvedRequests = approvedRequests;
    }

    public int getFulfilledRequests() {
        return fulfilledRequests;
    }

    public void setFulfilledRequests(int fulfilledRequests) {
        this.fulfilledRequests = fulfilledRequests;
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

    public Map<String, Integer> getBloodGroupCounts() {
        return bloodGroupCounts;
    }

    public void setBloodGroupCounts(Map<String, Integer> bloodGroupCounts) {
        this.bloodGroupCounts = bloodGroupCounts;
    }
}
