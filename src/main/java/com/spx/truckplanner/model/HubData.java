package com.spx.truckplanner.model;

import java.io.Serializable;

public class HubData implements Serializable {
    private String hubId;
    private String province;
    private String soc;
    private int firstMiles;
    private int lastMiles;
    private double lat;
    private double lon;
    private int fmRem;
    private int lmRem;

    public HubData() {
    }

    public HubData(String hubId, String province, String soc, int firstMiles, int lastMiles, double lat, double lon) {
        this.hubId = hubId;
        this.province = province;
        this.soc = soc;
        this.firstMiles = firstMiles;
        this.lastMiles = lastMiles;
        this.lat = lat;
        this.lon = lon;
        this.fmRem = firstMiles;
        this.lmRem = lastMiles;
    }

    public String getHubId() {
        return hubId;
    }

    public void setHubId(String hubId) {
        this.hubId = hubId;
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

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLon() {
        return lon;
    }

    public void setLon(double lon) {
        this.lon = lon;
    }

    public int getFmRem() {
        return fmRem;
    }

    public void setFmRem(int fmRem) {
        this.fmRem = fmRem;
    }

    public int getLmRem() {
        return lmRem;
    }

    public void setLmRem(int lmRem) {
        this.lmRem = lmRem;
    }

    public int getRemainingVolume() {
        return fmRem + lmRem;
    }
}
