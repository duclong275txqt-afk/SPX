package com.spx.truckplanner.model;

import java.io.Serializable;

public class RoutePlan implements Serializable {
    private String routeName;
    private String routePath;
    private String province;
    private String soc;
    private String vehicle;
    private int firstMiles;
    private int lastMiles;
    private double distance;
    private double baseCost;
    private double penalty;
    private double totalCost;

    public RoutePlan() {
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getRoutePath() {
        return routePath;
    }

    public void setRoutePath(String routePath) {
        this.routePath = routePath;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getSoc() {
        return soc;
    }

    public void setSoc(String soc) {
        this.soc = soc;
    }

    public String getVehicle() {
        return vehicle;
    }

    public void setVehicle(String vehicle) {
        this.vehicle = vehicle;
    }

    public int getFirstMiles() {
        return firstMiles;
    }

    public void setFirstMiles(int firstMiles) {
        this.firstMiles = firstMiles;
    }

    public int getLastMiles() {
        return lastMiles;
    }

    public void setLastMiles(int lastMiles) {
        this.lastMiles = lastMiles;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(double baseCost) {
        this.baseCost = baseCost;
    }

    public double getPenalty() {
        return penalty;
    }

    public void setPenalty(double penalty) {
        this.penalty = penalty;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }
}
