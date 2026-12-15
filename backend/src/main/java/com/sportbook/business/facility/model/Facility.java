package com.sportbook.business.facility.model;

import java.math.BigDecimal;
import java.util.Set;

public class Facility {

    private static final BigDecimal MIN_RATING = BigDecimal.ONE;
    private static final BigDecimal MAX_RATING = BigDecimal.valueOf(5);

    private final int facilityID;
    private final int ownerID;
    private String name;
    private String description;
    private String address;
    private String city;
    private GeoLocation location;
    private FacilityStatus status;
    private BigDecimal avgRating;

    public Facility(int ownerID, String name, String description, String address, String city,
                    GeoLocation location) {
        this(0, ownerID, name, description, address, city, location, FacilityStatus.PENDING, null);
    }

    public Facility(int facilityID, int ownerID, String name, String description, String address,
                    String city, GeoLocation location, FacilityStatus status, BigDecimal avgRating) {
        this.facilityID = facilityID;
        this.ownerID = ownerID;
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.location = location;
        this.status = status;
        this.avgRating = avgRating;
    }

    public void updateDetails(String name, String description, String address, String city,
                              GeoLocation location) {
        requireStatus(Set.of(FacilityStatus.PENDING, FacilityStatus.REJECTED));
        this.name = name;
        this.description = description;
        this.address = address;
        this.city = city;
        this.location = location;
        this.status = FacilityStatus.PENDING;
    }

    public void approve() {
        requireStatus(Set.of(FacilityStatus.PENDING));
        status = FacilityStatus.APPROVED;
    }

    public void reject() {
        requireStatus(Set.of(FacilityStatus.PENDING));
        status = FacilityStatus.REJECTED;
    }

    public void deactivate() {
        requireStatus(Set.of(FacilityStatus.APPROVED));
        status = FacilityStatus.INACTIVE;
    }

    public void reactivate() {
        requireStatus(Set.of(FacilityStatus.INACTIVE));
        status = FacilityStatus.PENDING;
    }

    public void updateAverageRating(BigDecimal avgRating) {
        if (avgRating != null && (avgRating.compareTo(MIN_RATING) < 0 || avgRating.compareTo(MAX_RATING) > 0)) {
            throw new IllegalArgumentException("Average rating must be between 1 and 5");
        }
        this.avgRating = avgRating;
    }

    public boolean isOwnedBy(int userID) {
        return ownerID == userID;
    }

    public boolean isPublic() {
        return status == FacilityStatus.APPROVED;
    }

    private void requireStatus(Set<FacilityStatus> allowed) {
        if (!allowed.contains(status)) {
            throw new IllegalArgumentException("Transition not allowed from status " + status);
        }
    }

    public int getFacilityID() {
        return facilityID;
    }

    public int getOwnerID() {
        return ownerID;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public GeoLocation getLocation() {
        return location;
    }

    public FacilityStatus getStatus() {
        return status;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }
}
