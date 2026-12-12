package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.Facility;
import com.sportbook.business.facility.model.FacilityStatus;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.common.security.User;
import java.math.BigDecimal;
import java.util.List;

public interface FacilityService {

    Facility registerFacility(User owner, String name, String description, String address, String city,
                              GeoLocation location);

    Facility updateFacility(User owner, int facilityID, String name, String description, String address,
                            String city, GeoLocation location);

    void reviewFacility(User admin, int facilityID, boolean approved);

    void changeFacilityStatus(User user, int facilityID, FacilityStatus status);

    void updateAverageRating(int facilityID, BigDecimal avgRating);

    List<Facility> getFacilitiesByStatus(User admin, FacilityStatus status);

    List<Facility> getFacilitiesByOwner(User owner);
}
