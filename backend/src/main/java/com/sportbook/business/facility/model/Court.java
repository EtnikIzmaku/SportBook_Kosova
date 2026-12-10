package com.sportbook.business.facility.model;

public class Court {

    private final int courtID;
    private final String name;
    private final int capacity;
    private final String surfaceType;
    private final boolean isIndoor;
    private CourtStatus status;
    private final Facility facility;
    private final Sport sport;

    public Court(Facility facility, Sport sport, String name, int capacity, String surfaceType,
                 boolean isIndoor) {
        this(0, name, capacity, surfaceType, isIndoor, CourtStatus.AVAILABLE, facility, sport);
    }

    public Court(int courtID, String name, int capacity, String surfaceType, boolean isIndoor,
                 CourtStatus status, Facility facility, Sport sport) {
        this.courtID = courtID;
        this.name = name;
        this.capacity = capacity;
        this.surfaceType = surfaceType;
        this.isIndoor = isIndoor;
        this.status = status;
        this.facility = facility;
        this.sport = sport;
    }

    public void changeStatus(CourtStatus newStatus) {
        boolean allowed = switch (newStatus) {
            case MAINTENANCE -> status == CourtStatus.AVAILABLE;
            case CLOSED -> status == CourtStatus.AVAILABLE || status == CourtStatus.MAINTENANCE;
            case AVAILABLE -> status == CourtStatus.MAINTENANCE || status == CourtStatus.CLOSED;
        };
        if (!allowed) {
            throw new IllegalArgumentException("Transition not allowed from " + status + " to " + newStatus);
        }
        status = newStatus;
    }

    public boolean isBookable() {
        return status == CourtStatus.AVAILABLE && facility.isPublic();
    }

    public int getCourtID() {
        return courtID;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public boolean isIndoor() {
        return isIndoor;
    }

    public CourtStatus getStatus() {
        return status;
    }

    public Facility getFacility() {
        return facility;
    }

    public Sport getSport() {
        return sport;
    }
}
