package com.spx.truckplanner.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class TruckPlanResult implements Serializable {
    private List<RoutePlan> routes;
    private int totalHubs;
    private int totalFirstMiles;
    private int totalLastMiles;
    private int used1T9;
    private int used5T;
    private double totalDistance;
    private double totalBaseCost;
    private double totalPenalty;
    private double totalCost;
    private Map<String, Integer> socCounts;
    private Map<String, Integer> provinceCounts;
    private Map<String, Long> provinceVolumes;

    public List<RoutePlan> getRoutes() {
        return routes;
    }

    public void setRoutes(List<RoutePlan> routes) {
        this.routes = routes;
    }

    public int getTotalHubs() {
        return totalHubs;
    }

    public void setTotalHubs(int totalHubs) {
        this.totalHubs = totalHubs;
    }

    public int getTotalFirstMiles() {
        return totalFirstMiles;
    }

    public void setTotalFirstMiles(int totalFirstMiles) {
        this.totalFirstMiles = totalFirstMiles;
    }

    public int getTotalLastMiles() {
        return totalLastMiles;
    }

    public void setTotalLastMiles(int totalLastMiles) {
        this.totalLastMiles = totalLastMiles;
    }

    public int getUsed1T9() {
        return used1T9;
    }

    public void setUsed1T9(int used1T9) {
        this.used1T9 = used1T9;
    }

    public int getUsed5T() {
        return used5T;
    }

    public void setUsed5T(int used5T) {
        this.used5T = used5T;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    public double getTotalBaseCost() {
        return totalBaseCost;
    }

    public void setTotalBaseCost(double totalBaseCost) {
        this.totalBaseCost = totalBaseCost;
    }

    public double getTotalPenalty() {
        return totalPenalty;
    }

    public void setTotalPenalty(double totalPenalty) {
        this.totalPenalty = totalPenalty;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public Map<String, Integer> getSocCounts() {
        return socCounts;
    }

    public void setSocCounts(Map<String, Integer> socCounts) {
        this.socCounts = socCounts;
    }

    public Map<String, Integer> getProvinceCounts() {
        return provinceCounts;
    }

    public void setProvinceCounts(Map<String, Integer> provinceCounts) {
        this.provinceCounts = provinceCounts;
    }

    public Map<String, Long> getProvinceVolumes() {
        return provinceVolumes;
    }

    public void setProvinceVolumes(Map<String, Long> provinceVolumes) {
        this.provinceVolumes = provinceVolumes;
    }
}
