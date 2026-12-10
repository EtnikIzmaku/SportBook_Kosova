package com.sportbook.business.facility.model;

public class Sport {

    private final int sportID;
    private final String name;
    private final String description;

    public Sport(int sportID, String name, String description) {
        this.sportID = sportID;
        this.name = name;
        this.description = description;
    }

    public int getSportID() {
        return sportID;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
